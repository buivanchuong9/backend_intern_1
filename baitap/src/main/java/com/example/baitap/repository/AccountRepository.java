package com.example.baitap.repository;

import com.example.baitap.dto.response.statistic.CustomerBalanceResponse;
import com.example.baitap.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {
    boolean existsByAccountNumber(String accountNumber); 

    boolean existsByCustomerId(Long customerId);

    /** lock dong (for update) de 2 giao dich cung luc khong ghi de so du nhau **/
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    /** khóa nhiều tài khoản, luôn theo thứ tự id tăng dần để tránh deadlock khi 2 người chuyển chéo nhau **/
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.accountNumber in :numbers order by a.id")
    List<Account> findAllByAccountNumberInForUpdate(@Param("numbers") Collection<String> numbers);

    /** ===== thống kê bằng SQL ===== **/
    @Query("select sum(a.balance) from Account a")
    BigDecimal sumAllBalance();

    @Query("select a.status, count(a) from Account a group by a.status")
    List<Object[]> countGroupByStatus();

    @Query("""
            select new com.example.baitap.dto.response.statistic.CustomerBalanceResponse(
                c.id, c.customerCode, c.fullName, sum(a.balance))
            from Account a join a.customer c
            group by c.id, c.customerCode, c.fullName
            order by sum(a.balance) desc, c.id asc
            """)
    List<CustomerBalanceResponse> findCustomerBalances(Pageable pageable);

    /** ===== dùng cho bản thống kê bằng Stream ===== **/
    @Query("select a from Account a join fetch a.customer")
    List<Account> findAllWithCustomer();
}
