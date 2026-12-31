package com.example.baitap.dto.response;

import com.example.baitap.entity.enums.TransactionStatus;
import com.example.baitap.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TransactionResponse(
        Long id,
        String transactionCode,
        TransactionType transactionType,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        BigDecimal fee,
        String description,
        TransactionStatus status,
        LocalDateTime createdAt,
        List<BalanceHistoryResponse> balanceChanges
) {}
