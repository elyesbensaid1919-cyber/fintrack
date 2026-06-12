package com.fintrack.budget.entity;

/**
 * The time window a budget limit applies to.
 * Stored as a PostgreSQL ENUM (budget_period) — same values must match the SQL migration.
 */
public enum BudgetPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}
