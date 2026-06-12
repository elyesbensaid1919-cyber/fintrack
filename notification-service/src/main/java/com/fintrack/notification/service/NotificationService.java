package com.fintrack.notification.service;

import com.fintrack.notification.document.Notification;
import com.fintrack.notification.dto.NotificationResponse;
import com.fintrack.notification.exception.NotificationNotFoundException;
import com.fintrack.notification.repository.NotificationRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * NotificationService — read and mark-as-read operations.
 *
 * Deliberately simple: no creation logic (that's the Kafka listener's job),
 * no deletion (notifications are permanent audit log entries).
 *
 * Two query modes:
 *   - getAll()       → full history, newest first
 *   - getUnread()    → only unread (for notification badge count)
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * GET /api/v1/notifications
     * Returns all notifications for the authenticated user, newest first.
     */
    public List<NotificationResponse> getAllNotifications(Jwt jwt) {
        return notificationRepository
                .findAllByUserIdOrderByCreatedAtDesc(jwt.getSubject())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /**
     * GET /api/v1/notifications/unread
     * Returns only unread notifications. Frontend uses this to show the badge count.
     */
    public List<NotificationResponse> getUnreadNotifications(Jwt jwt) {
        return notificationRepository
                .findAllByUserIdAndReadFalseOrderByCreatedAtDesc(jwt.getSubject())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /**
     * PATCH /api/v1/notifications/{id}/read
     * Marks a single notification as read.
     * Ownership is enforced via findByIdAndUserId — users can only mark
     * their own notifications as read.
     */
    public NotificationResponse markAsRead(String id, Jwt jwt) {
        Notification notification = notificationRepository
                .findByIdAndUserId(id, jwt.getSubject())
                .orElseThrow(() -> new NotificationNotFoundException(id));

        notification.markAsRead();
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    /**
     * PATCH /api/v1/notifications/read-all
     * Marks every unread notification as read in one shot.
     * Useful for the "mark all as read" button in the UI.
     */
    public void markAllAsRead(Jwt jwt) {
        List<Notification> unread = notificationRepository
                .findAllByUserIdAndReadFalseOrderByCreatedAtDesc(jwt.getSubject());

        unread.forEach(Notification::markAsRead);
        notificationRepository.saveAll(unread);
    }
}
