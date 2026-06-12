package com.fintrack.notification.dto;

import com.fintrack.notification.document.Notification;

import java.math.BigDecimal;
import java.time.Instant;

public record NotificationResponse(
        String     id,
        String     userId,
        String     category,
        String     period,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        String     message,
        boolean    read,
        Instant    createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getUserId(),
                n.getCategory(),
                n.getPeriod(),
                n.getLimitAmount(),
                n.getSpentAmount(),
                n.getMessage(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
