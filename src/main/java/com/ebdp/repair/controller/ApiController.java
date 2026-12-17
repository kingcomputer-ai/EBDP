package com.ebdp.repair.controller;

import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Authenticated JSON endpoints for dynamic frontend updates.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final NotificationService notificationService;

    public ApiController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Returns the minimum identity and role information needed to render an
     * authenticated navigation bar. This endpoint is protected by the
     * application-wide authenticated-route rule in SecurityConfig.
     */
    @GetMapping("/account/session")
    public Map<String, Object> session(@AuthenticationPrincipal CustomUserDetails user) {
        return Map.of(
                "authenticated", true,
                "displayName", user.getFullName(),
                "role", user.getRoleName().name(),
                "unreadNotifications", notificationService.countUnread(user.getUserId())
        );
    }

    @GetMapping("/notifications/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal CustomUserDetails user) {
        if (user == null) {
            return Map.of("unreadCount", 0L);
        }
        return Map.of("unreadCount", notificationService.countUnread(user.getUserId()));
    }

    @PostMapping("/notifications/{id}/read")
    public Map<String, String> markRead(@PathVariable Long id,
                                        @AuthenticationPrincipal CustomUserDetails user) {
        notificationService.markAsRead(id, user.getUserId());
        return Map.of("status", "ok");
    }
}
