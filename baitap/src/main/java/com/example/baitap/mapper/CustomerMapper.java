package com.example.baitap.mapper;

import com.example.baitap.dto.request.CustomerCreateRequest;
import com.example.baitap.dto.request.CustomerUpdateRequest;
import com.example.baitap.dto.response.CustomerResponse;
import com.example.baitap.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public Customer toEntity(CustomerCreateRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setAddress(request.address());
        customer.setNationalId(request.nationalId());
        return customer;
    }
    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerCode(),
                customer.getFullName(),
                customer.getDateOfBirth(),
                customer.getNationalId(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getCustomerType(),
                customer.getAddress(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
    public void updateEntity(Customer customer, CustomerUpdateRequest request) {
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setAddress(request.address());
        if (request.customerType() != null) {
            customer.setCustomerType(request.customerType());
        }
        if (request.status() != null) {
            customer.setStatus(request.status());
        }
    }
}
