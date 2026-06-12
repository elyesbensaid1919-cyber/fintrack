package com.fintrack.transaction.dto;

import com.fintrack.transaction.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body for PUT /api/v1/transactions/{id}
 * All fields optional — null means "don't change this field".
 */
public record UpdateTransactionRequest(

        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        BigDecimal amount,

        TransactionType type,

        @Size(max = 100, message = "Category must be 100 characters or fewer")
        String category,

        @Size(max = 500, message = "Description must be 500 characters or fewer")
        String description,

        LocalDate date
) {}
