package com.fintrack.budget.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * BudgetAlertEvent — published to "budget.alert" Kafka topic when a user
 * exceeds their budget limit for a category in a period.
 *
 * notification-service will consume this event and store a notification
 * for the user to see in the frontend.
 *
 * Fields chosen to give notification-service everything it needs to build
 * a human-readable message without any extra DB lookups:
 *   "You've spent $320 of your $300 Food budget this month!"
 */
public record BudgetAlertEvent(
        UUID       budgetId,
        String     userId,
        String     category,
        String     period,          // "MONTHLY", "WEEKLY", "YEARLY"
        BigDecimal limitAmount,     // the budget cap
        BigDecimal spentAmount      // how much was actually spent (exceeds limit)
) {}
