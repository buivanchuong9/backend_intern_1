package com.example.baitap.entity;

import com.example.baitap.entity.enums.BalanceHistoryType;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Mỗi dòng là một lần số dư của 1 tài khoản thay đổi do 1 giao dịch (chuyển tiền sẽ có 2 dòng) **/
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED) /** chỉ dùng JPA**/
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

    @Builder
    private BalanceHistory(Transaction transaction, Account account, BigDecimal amount,
                           BigDecimal balanceBefore, BigDecimal balanceAfter, BalanceHistoryType type) {
        this.transaction = transaction;
        this.account = account;
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.type = type != null ? type : BalanceHistoryType.TRANSACTION;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BalanceHistoryType type;
}
