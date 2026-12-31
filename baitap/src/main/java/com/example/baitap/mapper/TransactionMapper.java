package com.example.baitap.mapper;

import java.util.ArrayList;
import com.example.baitap.dto.response.BalanceHistoryResponse;
import com.example.baitap.dto.response.TransactionResponse;
import com.example.baitap.entity.BalanceHistory;
import com.example.baitap.entity.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransactionMapper {
    public TransactionResponse toResponse(Transaction tx, List<BalanceHistory> histories) {
        return new TransactionResponse(
                tx.getId(),
                tx.getTransactionCode(),
                tx.getTransactionType(),
                tx.getSourceAccount() == null ? null : tx.getSourceAccount().getAccountNumber(),
                tx.getDestinationAccount() == null ? null : tx.getDestinationAccount().getAccountNumber(),
                tx.getAmount(),
                tx.getFee(),
                tx.getDescription(),
                tx.getStatus(),
                tx.getCreatedAt(),
                histories.stream().map(this::toHistoryResponse).toList()
        );
    }

    public BalanceHistoryResponse toHistoryResponse(BalanceHistory history){
        return new BalanceHistoryResponse(
                history.getAccount().getAccountNumber(),
                history.getAmount(),
                history.getBalanceBefore(),
                history.getBalanceAfter(),
                history.getType()
        );
    }
}
