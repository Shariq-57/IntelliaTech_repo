package com.example.demo.dto.response;

import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionRef,
        TransactionType type,
        TransactionStatus status,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String description,
        String sourceAccountNumber,
        String targetAccountNumber,
        String performedBy,         // User Name
        LocalDateTime createdAt
) {}