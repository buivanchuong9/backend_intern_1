package com.example.baitap.dto.response;

import com.example.baitap.entity.enums.AccountStatus;

import java.math.BigDecimal;


public record BalanceResponse(
        String accountNumber,
        BigDecimal balance,
        AccountStatus status
) {}
