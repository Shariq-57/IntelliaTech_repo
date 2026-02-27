package com.example.demo.dto.response;

import com.example.demo.enums.AccountStatus;
import com.example.demo.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType type,
        AccountStatus status,
        BigDecimal balance,
        BigDecimal minimumBalance,
        String currency,
        String customerName,
        String branchName,
        LocalDateTime openedAt
) {
}