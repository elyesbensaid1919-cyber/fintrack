package com.fintrack.budget.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

/**
 * Only limitAmount is updatable.
 * category and period define the budget rule's identity — changing them
 * would be equivalent to deleting and creating a new rule.
 */
public record UpdateBudgetRequest(

        @DecimalMin(value = "0.01", message = "Limit amount must be greater than 0")
        BigDecimal limitAmount
) {}
