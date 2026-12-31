package com.example.baitap.dto.response;

import com.example.baitap.entity.enums.BalanceHistoryType;
import java.math.BigDecimal;


public record BalanceHistoryResponse(
        String accountNumber,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        BalanceHistoryType type
) {}
