package com.example.baitap.service.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class TransferFee {
    private static final BigDecimal MIN = new BigDecimal("2000");
    private static final BigDecimal MAX = new BigDecimal("50000");

    private TransferFee() {
    }
    static BigDecimal byRate(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate)
                .setScale(0, RoundingMode.HALF_UP)
                .max(MIN)
                .min(MAX);
    }
}
