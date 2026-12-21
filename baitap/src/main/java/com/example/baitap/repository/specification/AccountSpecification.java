package com.example.baitap.repository.specification;

import java.util.Optional;
import com.example.baitap.dto.request.AccountSearchRequest;
import com.example.baitap.entity.Account;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public final class AccountSpecification {
    private AccountSpecification(){
    }

    public static Specification<Account> search(AccountSearchRequest request){
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(request.accountNumber())) {
                predicates.add(cb.equal(root.get("accountNumber"), request.accountNumber()));
            }
            if(request.customerId() != null) {
                predicates.add(cb.equal(root.get("customer").get("id"), request.customerId()));
            }
            if(request.accountType() != null) { 
                predicates.add(cb.equal(root.get("accountType"), request.accountType()));
            }
            if (request.status() != null){
                predicates.add(cb.equal(root.get("status"), request.status()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
