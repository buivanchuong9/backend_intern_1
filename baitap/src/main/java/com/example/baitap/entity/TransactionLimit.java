package com.example.baitap.entity;

import com.example.baitap.entity.enums.CustomerType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Getter
@Entity
@Immutable
@Table(name = "transaction_limits")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionLimit {
    @Id@Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false)
    private CustomerType customerType;

    @Column(name = "per_transaction", nullable = false)
    private BigDecimal perTransaction;

    @Column(name = "daily_amount", nullable = false)
    private BigDecimal dailyAmount;

    @Column(name = "daily_count", nullable = false)
    private int dailyCount;
}
