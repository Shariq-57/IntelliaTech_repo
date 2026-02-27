package com.example.demo.dto.request;

import com.example.demo.enums.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AccountRequest(

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Branch ID is required")
        Long branchId,

        @NotNull(message = "Account type is required")
        AccountType type,

        @NotNull(message = "Initial deposit is required")
        @DecimalMin(value = "500.00", message = "Minimum initial deposit is 500.00")
        BigDecimal initialDeposit,

        @NotBlank(message = "Currency is required")
        String currency
) {}