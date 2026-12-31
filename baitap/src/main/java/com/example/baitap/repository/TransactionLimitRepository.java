package com.example.baitap.repository;

import com.example.baitap.entity.Customer;
import com.example.baitap.entity.TransactionLimit;
import com.example.baitap.entity.enums.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionLimitRepository extends JpaRepository<TransactionLimit, CustomerType> {

}
