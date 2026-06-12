package com.fintrack.budget.dto;

import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.entity.BudgetPeriod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BudgetResponse(
        UUID        id,
        String      userId,
        String      category,
        BigDecimal  limitAmount,
        BudgetPeriod period,
        Instant     createdAt,
        Instant     updatedAt
) {
    public static BudgetResponse from(Budget b) {
        return new BudgetResponse(
                b.getId(), b.getUserId(), b.getCategory(),
                b.getLimitAmount(), b.getPeriod(),
                b.getCreatedAt(), b.getUpdatedAt()
        );
    }
}
