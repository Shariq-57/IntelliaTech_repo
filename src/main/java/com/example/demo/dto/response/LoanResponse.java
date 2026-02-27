package com.example.demo.dto.response;

import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.LoanType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        String loanNumber,
        LoanType type,
        LoanStatus status,
        BigDecimal principalAmount,
        BigDecimal outstandingBalance,
        Double interestRate,
        Integer tenureMonths,
        BigDecimal monthlyInstallment,
        LocalDate startDate,
        LocalDate endDate,
        String customerName,
        String approvedBy,          // User Name
        LocalDateTime createdAt
) {}