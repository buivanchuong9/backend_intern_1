package com.example.baitap.dto.response.statistic;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionStatisticResponse(
        LocalDate fromDate,
        LocalDate toDate,
        BigDecimal totalDeposit,
        long depositCount,
        BigDecimal totalWithdraw,
        long withdrawCount
){}
