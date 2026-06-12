package com.fintrack.transaction.dto;

import com.fintrack.transaction.entity.Transaction;
import com.fintrack.transaction.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * What the API returns for every transaction endpoint.
 * Converts from the internal Transaction entity to the public API shape.
 */
public record TransactionResponse(
        UUID            id,
        String          userId,
        BigDecimal      amount,
        TransactionType type,
        String          category,
        String          description,
        LocalDate       date,
        Instant         createdAt,
        Instant         updatedAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getUserId(),
                t.getAmount(),
                t.getType(),
                t.getCategory(),
                t.getDescription(),
                t.getDate(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
