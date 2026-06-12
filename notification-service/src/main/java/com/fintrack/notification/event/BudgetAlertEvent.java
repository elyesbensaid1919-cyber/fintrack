package com.fintrack.notification.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Local copy of the BudgetAlertEvent published by budget-service.
 * Field names must exactly match the JSON that budget-service serializes.
 */
public record BudgetAlertEvent(
        UUID       budgetId,
        String     userId,
        String     category,
        String     period,
        BigDecimal limitAmount,
        BigDecimal spentAmount
) {}
