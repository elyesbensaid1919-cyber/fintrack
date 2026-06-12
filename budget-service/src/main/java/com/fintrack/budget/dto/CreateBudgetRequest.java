package com.fintrack.budget.dto;

import com.fintrack.budget.entity.BudgetPeriod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateBudgetRequest(

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must be 100 characters or fewer")
        String category,

        @NotNull(message = "Limit amount is required")
        @DecimalMin(value = "0.01", message = "Limit amount must be greater than 0")
        BigDecimal limitAmount,

        @NotNull(message = "Period is required (WEEKLY, MONTHLY, or YEARLY)")
        BudgetPeriod period
) {}
