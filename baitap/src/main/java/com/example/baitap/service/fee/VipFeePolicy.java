package com.example.baitap.service.fee;

import com.example.baitap.entity.enums.CustomerType;
import com.example.baitap.entity.enums.TransactionType;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class VipFeePolicy implements  FeePolicy {
    private static final BigDecimal TRANSFER_RATE = new BigDecimal("0.0005"); /** 0.05% */

    @Override
    public CustomerType customerType() {
        return CustomerType.VIP;
    }

    @Override
    public BigDecimal calculateFee(TransactionType transactionType, BigDecimal amount) {
        return transactionType == TransactionType.TRANSFER ? TransferFee.byRate(amount, TRANSFER_RATE) : BigDecimal.ZERO;
    }
}
