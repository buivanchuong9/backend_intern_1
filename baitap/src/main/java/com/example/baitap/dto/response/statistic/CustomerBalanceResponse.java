package com.example.baitap.dto.response.statistic;

import java.math.BigDecimal;

public record CustomerBalanceResponse(
        Long customerId,
        String customerCode,
        String fullName,
        BigDecimal totalBalance
) {}
