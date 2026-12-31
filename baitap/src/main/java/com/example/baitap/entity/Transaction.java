package com.example.baitap.entity;

import com.example.baitap.entity.enums.TransactionStatus;
import com.example.baitap.entity.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Giao dịch đã lưu thì không được sửa/xóa nên đánh dấu @Immutable,
 * Hibernate sẽ không sinh câu UPDATE cho entity này.
 **/
@Getter
/** chỉ dùng JPA**/
@Immutable
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_code", nullable = false, unique = true, updatable = false)
    private String transactionCode;

    /**
     * nạp tiền thì không có tài khoản nguồn
     **/
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    private Account sourceAccount;

    /**
     * rút tiền thì không có tài khoản đích
     **/
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account_id")
    private Account destinationAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;


    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    private String description;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.SUCCESS;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Transaction() {
    }

    @PrePersist
    protected void onCreate() {

        this.createdAt = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    @Builder
    private Transaction(String transactionCode, TransactionType transactionType, Account sourceAccount, Account destinationAccount, BigDecimal amount, BigDecimal fee, String description) {
        this.transactionCode = transactionCode;
        this.transactionType = transactionType;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.description = description;
        this.fee = fee != null ? fee : BigDecimal.ZERO;
    }

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal fee;
}
