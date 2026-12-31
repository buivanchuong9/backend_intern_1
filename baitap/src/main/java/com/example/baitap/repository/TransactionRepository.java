package com.example.baitap.repository;

import com.example.baitap.entity.Transaction;
import com.example.baitap.entity.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    boolean existsByTransactionCode(String transactionCode);

    /** thống kê nạp/rút bằng SQL: để database tự group by và sum **/
    @Query("""
            select t.transactionType, sum(t.amount), count(t)
            from Transaction t
            where t.transactionType in :types
              and t.status = com.example.baitap.entity.enums.TransactionStatus.SUCCESS
              and t.createdAt >= :from and t.createdAt < :to
            group by t.transactionType
            """)
    List<Object[]> summarizeByType(@Param("types") Collection<TransactionType> types,
                                   @Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to);

    /** bản Stream: lấy hết dòng về rồi Java tự cộng **/
    @Query("""
            select t from Transaction t
            where t.transactionType in :types
              and t.status = com.example.baitap.entity.enums.TransactionStatus.SUCCESS
              and t.createdAt >= :from and t.createdAt < :to
            """)
    List<Transaction> findForStatistic(@Param("types") Collection<TransactionType> types,
                                       @Param("from") LocalDateTime from,
                                       @Param("to") LocalDateTime to);

    /** tổng tiền (không gồm phí) và số lần rút/chuyển thành công của 1 khách trong khoảng thời gian **/
    @Query("""
        select new com.example.baitap.repository.DailyUsage(coalesce(sum(t.amount), 0), count(t))
        from Transaction t
        where t.sourceAccount.customer.id = :customerId
          and t.transactionType in :types
          and t.status = com.example.baitap.entity.enums.TransactionStatus.SUCCESS
          and t.createdAt >= :from and t.createdAt < :to
        """)
    DailyUsage sumDailyUsage(@Param("customerId") Long customerId,
                             @Param("types") Collection<TransactionType> types,
                             @Param("from") LocalDateTime from,
                             @Param("to") LocalDateTime to);
}
