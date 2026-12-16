package com.ebdp.repair.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.w3c.dom.NodeList;

@Service
public class OpenAiImageService {
    private static final int MAX_PROMPT_LENGTH = 1200;
    private static final long USER_COOLDOWN_MS = 60_000L;
    private static final String PUBLIC_PREFIX = "/uploads/media/ai/";
    private final RestClient client = RestClient.builder().baseUrl("https://api.openai.com/v1").build();
    @Value("${app.media.storage-dir:uploads/media}")
    private String mediaStorageDir;

    private Path directory() { return Path.of(mediaStorageDir, "ai").toAbsolutePath().normalize(); }
    private final ConcurrentHashMap<Long, Long> lastRequestByUser = new ConcurrentHashMap<>();

    @Value("${app.openai.api-key:}")
    private String apiKey;

    @Value("${app.openai.image-model:gpt-image-2.6-sunburst}")
    private String model;

    public record GeneratedMedia(String path, String imageId) {}

    public GeneratedMedia generate(Long userId, String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Image generation is not configured yet. Add OPENAI_API_KEY to the server environment.");
        }
        if (prompt == null || prompt.isBlank() || prompt.trim().length() > MAX_PROMPT_LENGTH) {
            throw new IllegalArgumentException("Enter a prompt between 1 and 1,200 characters.");
        }
        long now = System.currentTimeMillis();
        Long previous = lastRequestByUser.putIfAbsent(userId, now);
        if (previous != null) {
            if (now - previous < USER_COOLDOWN_MS) {
                throw new IllegalStateException("Please wait one minute before generating another image.");
            }
            lastRequestByUser.replace(userId, previous, now);
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "prompt", prompt.trim(),
                "size", "1024x1024",
                "quality", "low",
                "output_format", "png",
                "moderation", "auto",
                "safety_identifier", safetyIdentifier(userId),
                "n", 1
        );
        try {
            JsonNode response = client.post()
                    .uri("/images/generations")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            String encoded = response == null ? null : response.path("data").path(0).path("b64_json").asText(null);
            if (encoded == null || encoded.isBlank()) {
                throw new IllegalStateException("The image service returned no image data.");
            }
            byte[] bytes = Base64.getDecoder().decode(encoded);
            Path directory = directory();
            Files.createDirectories(directory);
            String imageId = UUID.randomUUID().toString();
            Path target = directory.resolve(imageId + ".png").normalize();
            if (!target.startsWith(directory)) throw new IllegalStateException("Invalid generated file path.");
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            // Persist ownership beside the generated file so it survives application restarts
            // when the configured media directory is mounted on persistent storage.
            Path ownerFile = directory.resolve(imageId + ".owner").normalize();
            if (!ownerFile.startsWith(directory)) throw new IllegalStateException("Invalid generated file path.");
            Files.writeString(ownerFile, userId.toString(), StandardOpenOption.CREATE_NEW);
            return new GeneratedMedia(PUBLIC_PREFIX + imageId + ".png", imageId);
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("Image generation failed. Check the server API configuration and usage limits.");
        } catch (IOException ex) {
            throw new IllegalStateException("The generated image could not be saved.");
        }
    }

    public String getImagePath(Long userId, String imageId) {
        validateOwnership(userId, imageId);
        return PUBLIC_PREFIX + imageId + ".png";
    }

    public String animate(Long userId, String imageId) {
        Path sourcePath = validateOwnership(userId, imageId);
        Path directory = directory();
        Path gifPath = directory.resolve(imageId + "-animated.gif").normalize();
        if (!gifPath.startsWith(directory)) throw new IllegalArgumentException("Invalid animation path.");
        try {
            BufferedImage source = ImageIO.read(sourcePath.toFile());
            if (source == null) throw new IllegalArgumentException("The source image could not be read.");
            writeAnimatedGif(source, gifPath);
            return PUBLIC_PREFIX + imageId + "-animated.gif";
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create the animated GIF.");
        }
    }

    private Path validateOwnership(Long userId, String imageId) {
        if (imageId == null || !imageId.matches("[0-9a-fA-F-]{36}") || userId == null) {
            throw new IllegalArgumentException("That image is not available in your account.");
        }
        Path directory = directory();
        Path source = directory.resolve(imageId + ".png").normalize();
        Path ownerFile = directory.resolve(imageId + ".owner").normalize();
        if (!source.startsWith(directory) || !ownerFile.startsWith(directory)
                || !Files.isRegularFile(source) || !Files.isRegularFile(ownerFile)) {
            throw new IllegalArgumentException("The source image could not be found.");
        }
        try {
            String ownerId = Files.readString(ownerFile).trim();
            if (!userId.toString().equals(ownerId)) {
                throw new IllegalArgumentException("That image does not belong to your account.");
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not verify image ownership.");
        }
        return source;
    }

    private void writeAnimatedGif(BufferedImage source, Path target) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersBySuffix("gif");
        if (!writers.hasNext()) throw new IllegalStateException("GIF encoding is unavailable.");
        ImageWriter writer = writers.next();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(Files.newOutputStream(target))) {
            writer.setOutput(output);
            writer.prepareWriteSequence(null);
            int width = source.getWidth();
            int height = source.getHeight();
            for (int i = 0; i < 8; i++) {
                double phase = (Math.PI * 2.0 * i) / 8.0;
                double zoom = 1.0 + 0.025 * (0.5 - 0.5 * Math.cos(phase));
                int drawWidth = (int) Math.round(width * zoom);
                int drawHeight = (int) Math.round(height * zoom);
                int x = (width - drawWidth) / 2 + (int) Math.round(Math.sin(phase) * 4);
                int y = (height - drawHeight) / 2 + (int) Math.round(Math.cos(phase) * 4);
                BufferedImage frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = frame.createGraphics();
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                graphics.drawImage(source, x, y, drawWidth, drawHeight, null);
                graphics.dispose();

                ImageTypeSpecifier type = ImageTypeSpecifier.createFromRenderedImage(frame);
                IIOMetadata metadata = writer.getDefaultImageMetadata(type, writer.getDefaultWriteParam());
                String format = metadata.getNativeMetadataFormatName();
                IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(format);
                IIOMetadataNode control = getNode(root, "GraphicControlExtension");
                control.setAttribute("disposalMethod", "none");
                control.setAttribute("userInputFlag", "FALSE");
                control.setAttribute("transparentColorFlag", "FALSE");
                control.setAttribute("delayTime", "20");
                control.setAttribute("transparentColorIndex", "0");
                if (i == 0) {
                    IIOMetadataNode extensions = getNode(root, "ApplicationExtensions");
                    IIOMetadataNode loop = new IIOMetadataNode("ApplicationExtension");
                    loop.setAttribute("applicationID", "NETSCAPE");
                    loop.setAttribute("authenticationCode", "2.0");
                    loop.setUserObject(new byte[]{0x1, 0x0, 0x0});
                    extensions.appendChild(loop);
                }
                metadata.setFromTree(format, root);
                writer.writeToSequence(new IIOImage(frame, null, metadata), writer.getDefaultWriteParam());
            }
            writer.endWriteSequence();
        } finally {
            writer.dispose();
        }
    }

    private String safetyIdentifier(Long userId) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(("ebdp-user:" + userId).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Could not create image safety identifier.", ex);
        }
    }

    private IIOMetadataNode getNode(IIOMetadataNode root, String name) {
        NodeList nodes = root.getElementsByTagName(name);
        if (nodes.getLength() > 0) return (IIOMetadataNode) nodes.item(0);
        IIOMetadataNode node = new IIOMetadataNode(name);
        root.appendChild(node);
        return node;
    }
}
