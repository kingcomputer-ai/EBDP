package com.ebdp.repair.service;

import com.ebdp.repair.entity.Notification;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.exception.UnauthorizedAccessException;
import com.ebdp.repair.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Handles creating and reading user notifications.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void notifyUser(User user, String title, String message) {
        if (user == null) {
            return;
        }
        notificationRepository.save(new Notification(user, title, message));
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(currentUserId)) {
            throw new UnauthorizedAccessException("You cannot modify another user's notification.");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        notifications.stream()
                .filter(n -> !n.isRead())
                .forEach(n -> n.setRead(true));
        notificationRepository.saveAll(notifications);
    }
}
