package com.example.demo.dto.request;

import com.example.demo.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransactionRequest(

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Minimum transaction amount is 1.00")
        BigDecimal amount,

        // FOR WITHDRAWAL OR DEPOSIT
        String sourceAccountNumber,

        // FOR TRANSFER
        String targetAccountNumber,

        String description
) {}