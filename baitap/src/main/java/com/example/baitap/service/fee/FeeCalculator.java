package com.example.baitap.service.fee;

import com.example.baitap.entity.enums.CustomerType;
import com.example.baitap.entity.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class FeeCalculator {
    private final Map<CustomerType, FeePolicy> policies = new EnumMap<>(CustomerType.class);

    /**String tự đưa tất cả clas impelement FeePolicy **/
    public FeeCalculator(List<FeePolicy> feePolicies) {
        feePolicies.forEach(Policy -> policies.put(Policy.customerType(), Policy));
    }

    public BigDecimal calculateFee(CustomerType customerType, TransactionType transactionType, BigDecimal amount) {
        return policies.get(customerType).calculateFee(transactionType, amount);
    }
}
