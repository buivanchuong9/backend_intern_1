package com.example.baitap.dto.response.statistic;

import com.example.baitap.entity.enums.AccountStatus;

import java.math.BigDecimal;
import java.util.Map;


public record OverviewStatisticResponse(
        long totalCustomers,
        long totalAccounts,
        Map<AccountStatus, Long> accountsByStatus,
        BigDecimal totalBalance
){}
