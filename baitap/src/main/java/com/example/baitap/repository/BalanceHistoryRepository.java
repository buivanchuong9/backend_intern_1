package com.example.baitap.repository;

import com.example.baitap.entity.BalanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface BalanceHistoryRepository extends JpaRepository<BalanceHistory, Long> {
    /** lấy biến động số dư của cả một trang giao dịch bằng 1 câu query, tránh N+1 **/
    List<BalanceHistory> findByTransactionIdInOrderByIdAsc(Collection<Long> transactionIds);
}
