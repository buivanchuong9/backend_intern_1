package com.example.baitap.service.fee;

import com.example.baitap.entity.enums.CustomerType;
import com.example.baitap.entity.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PremiumFeePolicy implements FeePolicy {
    @Override
    public CustomerType customerType() {
        return CustomerType.PREMIUM;
    }

    @Override
    public BigDecimal calculateFee(TransactionType transactionType, BigDecimal amount) {
        return BigDecimal.ZERO;
    }
}
