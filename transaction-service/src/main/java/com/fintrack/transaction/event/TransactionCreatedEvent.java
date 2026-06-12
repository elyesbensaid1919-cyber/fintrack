package com.fintrack.transaction.event;

import com.fintrack.transaction.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * TransactionCreatedEvent — the message published to the "transaction.created" Kafka topic.
 *
 * What is an event?
 *   An event is a notification that something happened in the past.
 *   "A transaction WAS created" — past tense.
 *   Consumers (budget-service) react to it asynchronously.
 *
 * Why a separate event class instead of reusing the entity?
 *   The entity is tied to the database — it has JPA annotations, an internal
 *   structure that might change. The event is the public contract between services.
 *   If you change the entity, you don't have to change the event (and therefore
 *   don't break downstream consumers).
 *
 * Why a record?
 *   Events are immutable — once published, they never change.
 *   Records enforce immutability by design and give us JSON serialization for free
 *   (Jackson can serialize records without any extra configuration).
 *
 * The budget-service will have an identical copy of this record.
 * In a larger system you'd put shared events in a separate Maven module,
 * but the CLAUDE.md scope says "keep it simple first" — duplication is fine here.
 */
public record TransactionCreatedEvent(
        UUID            transactionId,
        String          userId,
        BigDecimal      amount,
        TransactionType type,
        String          category,
        LocalDate       date
) {}
