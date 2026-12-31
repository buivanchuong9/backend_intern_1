package com.example.baitap.service.fee;

import com.example.baitap.entity.enums.CustomerType;
import com.example.baitap.entity.enums.TransactionType;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component

public class StandardFeePolicy implements  FeePolicy {
    private static final BigDecimal WITHDRAW_FEE = new BigDecimal("5000");
    private static final BigDecimal TRANSFER_RATE = new BigDecimal("0.001");

    @Override
    public CustomerType customerType() {
        return CustomerType.STANDARD;
    }

    @Override
    public BigDecimal calculateFee(TransactionType transactionType, BigDecimal amount) {
        return switch (transactionType) {
            case DEPOSIT -> BigDecimal.ZERO;
            case  WITHDRAW -> WITHDRAW_FEE;
            case TRANSFER -> TransferFee.byRate(amount, TRANSFER_RATE);
        };
    }
}
