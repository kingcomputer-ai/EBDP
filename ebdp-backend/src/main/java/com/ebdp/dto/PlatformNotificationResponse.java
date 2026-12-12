package com.ebdp.dto;

import com.ebdp.model.PlatformNotification;
import java.time.LocalDateTime;

public record PlatformNotificationResponse(Long id,String title,String message,
        LocalDateTime createdAt,LocalDateTime readAt) {
    public static PlatformNotificationResponse from(PlatformNotification n) {
        return new PlatformNotificationResponse(n.getId(),n.getTitle(),n.getMessage(),n.getCreatedAt(),n.getReadAt());
    }
}