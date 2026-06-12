package com.fintrack.transaction.entity;

/**
 * Enum stored as a PostgreSQL custom type (transaction_type in the migration).
 * JPA maps this Java enum to the DB enum automatically via @Enumerated.
 */
public enum TransactionType {
    INCOME,
    EXPENSE
}
