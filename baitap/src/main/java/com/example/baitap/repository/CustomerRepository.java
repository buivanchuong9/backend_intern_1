package com.example.baitap.repository;
import com.example.baitap.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerRepository extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {
    boolean existsByNationalId(String nationalId); // giống LinQ học ở C#

    boolean existsByCustomerCode(String customerCode);
}