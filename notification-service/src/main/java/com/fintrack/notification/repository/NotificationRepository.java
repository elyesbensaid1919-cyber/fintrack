package com.fintrack.notification.repository;

import com.fintrack.notification.document.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * NotificationRepository — data access for the "notifications" MongoDB collection.
 *
 * MongoRepository<Notification, String>
 *   ↔ JpaRepository<Entity, IdType>
 *   Same idea: extend the interface, get free CRUD methods.
 *   The second generic type is String because MongoDB ObjectIds are Strings.
 *
 * Method name conventions are identical to Spring Data JPA:
 *   findAllByUserId  → db.notifications.find({ user_id: userId })
 *   findByIdAndUserId → db.notifications.findOne({ _id: id, user_id: userId })
 */
public interface NotificationRepository extends MongoRepository<Notification, String> {

    /**
     * Returns all notifications for a user, newest first.
     * Used by GET /api/v1/notifications
     */
    List<Notification> findAllByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * Returns only unread notifications for a user.
     * Used for the unread count badge in the frontend.
     */
    List<Notification> findAllByUserIdAndReadFalseOrderByCreatedAtDesc(String userId);

    /**
     * Ownership-checked find — prevents user A from reading user B's notifications.
     */
    Optional<Notification> findByIdAndUserId(String id, String userId);
}
