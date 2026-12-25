package com.example.baitap.repository.specification;

import org.springframework.util.StringUtils;
import com.example.baitap.dto.request.CustomerSearchRequest;
import com.example.baitap.entity.Customer;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

public final class  CustomerSpecification {
    private CustomerSpecification() {
    }
    public static Specification<Customer> search(CustomerSearchRequest request) {
        return (root, query,cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(request.customerCode())) {
                predicates.add(cb.equal(root.get("customerCode"), request.customerCode()));
            }
            if (StringUtils.hasText(request.fullName())) {
                predicates.add(cb.like(cb.lower(root.get("fullName")), "%" + request.fullName().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(request.nationalId())) {
                predicates.add(cb.equal(root.get("nationalId"), request.nationalId()));
            }
            if (StringUtils.hasText(request.phone())) {
                predicates.add(cb.equal(root.get("phone"), request.phone()));
            }
            if (request.status() != null) {
                predicates.add(cb.equal(root.get("status"), request.status()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
