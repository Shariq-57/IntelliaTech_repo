package com.example.demo.dto.request;

import com.example.demo.enums.LoanType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanRequest(

        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Loan type is required")
        LoanType type,

        @NotNull(message = "Principal amount is required")
        @DecimalMin(value = "1000.00", message = "Minimum loan amount is 1000.00")
        BigDecimal principalAmount,

        @NotNull(message = "Interest rate is required")
        @DecimalMin(value = "0.1", message = "Interest rate must be greater than 0")
        Double interestRate,

        @NotNull(message = "Tenure is required")
        @Min(value = 1, message = "Minimum tenure is 1 month")
        @Max(value = 360, message = "Maximum tenure is 360 months")
        Integer tenureMonths
) {}