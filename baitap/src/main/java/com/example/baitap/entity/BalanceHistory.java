package com.example.baitap.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mỗi dòng là một lần số dư của 1 tài khoản thay đổi do 1 giao dịch (chuyển tiền sẽ có 2 dòng) **/
@Getter
@Setter
@NoArgsConstructor
@Immutable 
@Entity
@Table(name = "balance_histories")
public class BalanceHistory {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY) /** gía trị tự tăng**/
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable= false)
    private Account account;

    /** số tiền biến động, âm là trừ, dương là cộng **/
    @Column(nullable=false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_before", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "created_at", nullable= false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { 
        this.createdAt = LocalDateTime.now();
    }
}
