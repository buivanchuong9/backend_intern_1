package com.example.baitap.service.fee;

import com.example.baitap.entity.Customer;
import com.example.baitap.entity.enums.CustomerType;
import com.example.baitap.entity.enums.TransactionType;

import java.math.BigDecimal;

public interface FeePolicy {
    CustomerType customerType();
    BigDecimal calculateFee(TransactionType transactionType, BigDecimal amount);
}
