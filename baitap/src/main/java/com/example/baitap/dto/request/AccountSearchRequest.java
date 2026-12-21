package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.AccountStatus;
import com.example.baitap.entity.enums.AccountType;

public record AccountSearchRequest(
        String accountNumber,
        Long customerId,
        AccountType accountType,
        AccountStatus status
) {}
