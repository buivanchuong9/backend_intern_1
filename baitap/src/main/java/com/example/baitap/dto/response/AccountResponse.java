package com.example.baitap.dto.response;

import com.example.baitap.entity.enums.AccountStatus;
import com.example.baitap.entity.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record AccountResponse(
        Long id,
        String accountNumber,
        Long customerId,
        String customerName,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
