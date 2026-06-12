package com.fintrack.budget.exception;

import com.fintrack.budget.entity.BudgetPeriod;

public class DuplicateBudgetException extends RuntimeException {
    public DuplicateBudgetException(String category, BudgetPeriod period) {
        super("A budget for category '" + category + "' and period '" + period + "' already exists.");
    }
}
