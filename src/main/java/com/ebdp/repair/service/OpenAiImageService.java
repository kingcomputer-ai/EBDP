package com.ebdp.repair.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenAiImageService {
    private static final int MAX_PROMPT_LENGTH = 1200;
    private static final long USER_COOLDOWN_MS = 60_000L;
    private static final String PUBLIC_PREFIX = "/uploads/media/ai/";
    private final RestClient client = RestClient.builder().baseUrl("https://api.openai.com/v1").build();
    private final Path directory = Path.of("uploads", "media", "ai").toAbsolutePath().normalize();
    private final ConcurrentHashMap<Long, Long> lastRequestByUser = new ConcurrentHashMap<>();

    @Value("${app.openai.api-key:}")
    private String apiKey;

    @Value("${app.openai.image-model:gpt-image-2.6-sunburst}")
    private String model;

    public record GeneratedMedia(String path, String format) {}

    public GeneratedMedia generate(Long userId, String prompt, String format) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Image generation is not configured yet. Add OPENAI_API_KEY to the server environment.");
        }
        if (prompt == null || prompt.isBlank() || prompt.trim().length() > MAX_PROMPT_LENGTH) {
            throw new IllegalArgumentException("Enter a prompt between 1 and 1,200 characters.");
        }
        String outputFormat = "gif".equalsIgnoreCase(format) ? "gif" : "png";
        long now = System.currentTimeMillis();
        Long previous = lastRequestByUser.putIfAbsent(userId, now);
        if (previous != null) {
            if (now - previous < USER_COOLDOWN_MS) {
                throw new IllegalStateException("Please wait one minute before generating another image.");
            }
            lastRequestByUser.replace(userId, previous, now);
        }

        Map<String, Object> body = outputFormat.equals("gif")
                ? Map.of("model", model, "prompt", prompt.trim(), "size", "1024x1024",
                         "quality", "low", "output_format", "gif", "frame_count", 6,
                         "frame_duration_ms", 200, "moderation", "auto", "n", 1)
                : Map.of("model", model, "prompt", prompt.trim(), "size", "1024x1024",
                         "quality", "low", "output_format", "png", "moderation", "auto", "n", 1);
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
            Files.createDirectories(directory);
            String filename = UUID.randomUUID() + (outputFormat.equals("gif") ? ".gif" : ".png");
            Path target = directory.resolve(filename).normalize();
            if (!target.startsWith(directory)) throw new IllegalStateException("Invalid generated file path.");
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            return new GeneratedMedia(PUBLIC_PREFIX + filename, outputFormat);
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("Image generation failed. Check the server API configuration and usage limits.");
        } catch (IOException ex) {
            throw new IllegalStateException("The generated image could not be saved.");
        }
    }
}
