package com.fintrack.transaction.dto;

import com.fintrack.transaction.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body for POST /api/v1/transactions
 *
 * Validation annotations on each field:
 *   @NotNull  → field must be present in the JSON body
 *   @NotBlank → string must not be empty or whitespace-only
 *   @DecimalMin → amount must be positive
 *
 * If any validation fails, Spring throws MethodArgumentNotValidException
 * which GlobalExceptionHandler converts to a 400 response automatically.
 */
public record CreateTransactionRequest(

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        BigDecimal amount,

        @NotNull(message = "Type is required (INCOME or EXPENSE)")
        TransactionType type,

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must be 100 characters or fewer")
        String category,

        @Size(max = 500, message = "Description must be 500 characters or fewer")
        String description,         // Optional

        @NotNull(message = "Date is required")
        LocalDate date
) {}
