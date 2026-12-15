package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.MediaModerationStatus;
import com.ebdp.repair.entity.enums.MediaSourceType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Tracks uploaded repair/service images and AI-generated illustrations
 * with ownership, moderation status, and public visibility controls.
 */
@Entity
@Table(name = "media_assets", indexes = {
        @Index(name = "idx_media_owner", columnList = "owner_user_id"),
        @Index(name = "idx_media_status", columnList = "moderation_status")
})
public class MediaAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "media_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "prompt", length = 500)
    private String prompt;

    @Column(name = "file_url", nullable = false, length = 400)
    private String fileUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private MediaSourceType sourceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "moderation_status", nullable = false, length = 20)
    private MediaModerationStatus moderationStatus = MediaModerationStatus.PENDING;

    @Column(name = "publicly_visible", nullable = false)
    private boolean publiclyVisible = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public MediaSourceType getSourceType() { return sourceType; }
    public void setSourceType(MediaSourceType sourceType) { this.sourceType = sourceType; }

    public MediaModerationStatus getModerationStatus() { return moderationStatus; }
    public void setModerationStatus(MediaModerationStatus moderationStatus) { this.moderationStatus = moderationStatus; }

    public boolean isPubliclyVisible() { return publiclyVisible; }
    public void setPubliclyVisible(boolean publiclyVisible) { this.publiclyVisible = publiclyVisible; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
