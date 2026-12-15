package com.ebdp.repair.service;

import com.ebdp.repair.entity.MediaAsset;
import com.ebdp.repair.entity.RepairCategory;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.MediaModerationStatus;
import com.ebdp.repair.entity.enums.MediaSourceType;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.exception.UnauthorizedAccessException;
import com.ebdp.repair.repository.MediaAssetRepository;
import com.ebdp.repair.repository.RepairCategoryRepository;
import com.ebdp.repair.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Manages safe image uploads, optional real AI image generation (via env var API key),
 * ownership checks, and admin image moderation.
 */
@Service
public class MediaService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final MediaAssetRepository mediaRepository;
    private final UserRepository userRepository;
    private final RepairCategoryRepository categoryRepository;
    private final RateLimitService rateLimitService;

    @Value("${AI_IMAGE_API_KEY:}")
    private String aiImageApiKey;

    @Value("${AI_IMAGE_API_URL:https://api.openai.com/v1/images/generations}")
    private String aiImageApiUrl;

    public MediaService(MediaAssetRepository mediaRepository,
                        UserRepository userRepository,
                        RepairCategoryRepository categoryRepository,
                        RateLimitService rateLimitService) {
        this.mediaRepository = mediaRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.rateLimitService = rateLimitService;
    }

    public boolean isAiGenerationConfigured() {
        return aiImageApiKey != null && !aiImageApiKey.isBlank();
    }

    @Transactional
    public MediaAsset uploadImage(Long userId, String title, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Please choose an image file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BusinessRuleException("Image size must not exceed 5 MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessRuleException("Only JPG, PNG, and WEBP image files are allowed.");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        String ext = ALLOWED_EXTENSIONS.stream().filter(originalName::endsWith).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Unsupported file extension. Use .jpg, .png, or .webp."));

        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String safeFilename = UUID.randomUUID() + ext;
        try {
            Path dir = Path.of("uploads", "media");
            Files.createDirectories(dir);
            Files.write(dir.resolve(safeFilename), file.getBytes());
        } catch (IOException ex) {
            throw new BusinessRuleException("Could not store uploaded image.");
        }

        MediaAsset asset = new MediaAsset();
        asset.setOwner(owner);
        asset.setTitle((title != null && !title.isBlank()) ? title.trim() : "Uploaded Image");
        asset.setFileUrl("/uploads/media/" + safeFilename);
        asset.setSourceType(MediaSourceType.UPLOADED);
        asset.setModerationStatus(MediaModerationStatus.PENDING);
        asset.setPubliclyVisible(false);
        return mediaRepository.save(asset);
    }

    /**
     * Generates an AI illustration ONLY when AI_IMAGE_API_KEY is configured.
     * Never fakes a successful generation when credentials are missing.
     */
    @Transactional
    public MediaAsset generateAiIllustration(Long userId, String title, String prompt, String clientIp) {
        rateLimitService.checkLimit("ai-img:" + userId + ":" + clientIp, 5, 300);

        if (prompt == null || prompt.trim().length() < 8) {
            throw new BusinessRuleException("Please enter a clear description (at least 8 characters).");
        }
        if (!isAiGenerationConfigured()) {
            throw new BusinessRuleException(
                    "AI Image Generation is not configured. Set the AI_IMAGE_API_KEY environment variable to enable real generation.");
        }

        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        try {
            RestClient client = RestClient.create();
            Map<?, ?> response = client.post()
                    .uri(aiImageApiUrl)
                    .header("Authorization", "Bearer " + aiImageApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "prompt", "Clean repair service illustration (no text/watermarks): " + prompt.trim(),
                            "n", 1,
                            "size", "512x512",
                            "response_format", "b64_json"
                    ))
                    .retrieve()
                    .body(Map.class);

            if (response == null || !(response.get("data") instanceof List<?> data) || data.isEmpty()) {
                throw new BusinessRuleException("AI provider returned an empty response.");
            }
            Object first = data.get(0);
            if (!(first instanceof Map<?, ?> item) || item.get("b64_json") == null) {
                throw new BusinessRuleException("AI provider response did not contain image data.");
            }
            byte[] imageBytes = Base64.getDecoder().decode(String.valueOf(item.get("b64_json")));
            String safeFilename = "ai-" + UUID.randomUUID() + ".png";
            Path dir = Path.of("uploads", "media");
            Files.createDirectories(dir);
            Files.write(dir.resolve(safeFilename), imageBytes);

            MediaAsset asset = new MediaAsset();
            asset.setOwner(owner);
            asset.setTitle((title != null && !title.isBlank()) ? title.trim() : "AI Repair Illustration");
            asset.setPrompt(prompt.trim());
            asset.setFileUrl("/uploads/media/" + safeFilename);
            asset.setSourceType(MediaSourceType.AI_GENERATED);
            asset.setModerationStatus(MediaModerationStatus.PENDING);
            asset.setPubliclyVisible(false);
            return mediaRepository.save(asset);
        } catch (BusinessRuleException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessRuleException("AI image generation failed: " + ex.getMessage());
        }
    }

    @Transactional
    public void deleteMyMedia(Long mediaId, Long userId) {
        MediaAsset asset = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media asset not found"));
        if (!asset.getOwner().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You can only delete your own images.");
        }
        mediaRepository.delete(asset);
    }

    @Transactional
    public void moderateMedia(Long mediaId, MediaModerationStatus status, boolean publiclyVisible) {
        MediaAsset asset = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media asset not found"));
        asset.setModerationStatus(status);
        asset.setPubliclyVisible(status == MediaModerationStatus.APPROVED && publiclyVisible);
        mediaRepository.save(asset);
    }

    @Transactional
    public void adminDeleteMedia(Long mediaId) {
        MediaAsset asset = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media asset not found"));
        mediaRepository.delete(asset);
    }

    @Transactional
    public void updateCategoryImage(Long categoryId, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()
                || (!imageUrl.trim().startsWith("/images/")
                && !imageUrl.trim().startsWith("/uploads/media/")
                && !imageUrl.trim().startsWith("https://"))) {
            throw new BusinessRuleException("Category image must start with /images/, /uploads/media/, or https://");
        }
        RepairCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Repair category not found"));
        category.setImageUrl(imageUrl.trim());
        categoryRepository.save(category);
    }

    public List<MediaAsset> getUserMedia(Long userId) {
        return mediaRepository.findByOwnerIdOrderByCreatedAtDesc(userId);
    }

    public List<MediaAsset> getAllMedia() {
        return mediaRepository.findAllByOrderByCreatedAtDesc();
    }
}
