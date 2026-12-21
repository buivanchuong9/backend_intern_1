package com.example.baitap.repository.specification;

import com.example.baitap.dto.request.TransactionSearchRequest;
import com.example.baitap.entity.Account;
import com.example.baitap.entity.Transaction;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class TransactionSpecification {
    private TransactionSpecification() {
    }

    public static Specification<Transaction> search(TransactionSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (request.type() != null) {
                predicates.add(cb.equal(root.get("transactionType"),  request.type()));
            }
            /** tìm theo số tài khoản: là tài khoản nguồn hoặc tài khoản đích đều được **/
            if(StringUtils.hasText(request.accountNumber())) {
                Join<Transaction, Account> source = root.join("sourceAccount", JoinType.LEFT);
                Join<Transaction, Account> destination = root.join("destinationAccount", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.equal(source.get("accountNumber"), request.accountNumber()),
                        cb.equal(destination.get("accountNumber"), request.accountNumber())));
            }
            /** từ đầu ngày fromDate tới hết ngày toDate **/
            if(request.fromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.<LocalDateTime>get("createdAt"), request.fromDate().atStartOfDay())); 
            }
            if (request.toDate() != null){
                predicates.add(cb.lessThan(
                        root.<LocalDateTime>get("createdAt"), request.toDate().plusDays(1).atStartOfDay()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** lịch sử của 1 tài khoản: giao dịch mà tài khoản đó là nguồn hoặc đích **/
    public static Specification<Transaction> byAccountId(Long accountId) {
        return (root, query,cb) -> {
            Join<Transaction, Account> source = root.join("sourceAccount",JoinType.LEFT);
            Join<Transaction, Account> destination = root.join("destinationAccount", JoinType.LEFT);
            return cb.or(
                    cb.equal(source.get("id"), accountId),
                    cb.equal(destination.get("id"), accountId));
        };
    }
}
