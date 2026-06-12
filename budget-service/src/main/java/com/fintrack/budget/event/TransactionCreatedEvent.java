package com.fintrack.budget.event;

import com.fintrack.budget.entity.BudgetPeriod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Local copy of the event published by transaction-service.
 *
 * Why duplicate it instead of sharing a module?
 *   In a real large system you'd publish a shared "events" Maven module.
 *   The CLAUDE.md scope says "keep it simple first" — duplication between
 *   two services is acceptable at this scale.
 *
 * IMPORTANT: field names and types must exactly match what transaction-service
 * serializes to JSON, or deserialization will silently produce nulls.
 *
 * Note: TransactionType from transaction-service maps to our own enum here.
 * We define it inline as a nested enum to stay self-contained.
 */
public record TransactionCreatedEvent(
        UUID            transactionId,
        String          userId,
        BigDecimal      amount,
        TransactionType type,
        String          category,
        LocalDate       date
) {
    /** Mirrors the enum in transaction-service — must match exactly. */
    public enum TransactionType {
        INCOME, EXPENSE
    }
}
