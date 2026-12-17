package com.example.baitap.service;

import com.example.baitap.dto.request.CustomerCreateRequest;
import com.example.baitap.dto.request.CustomerUpdateRequest;
import com.example.baitap.dto.response.CustomerResponse;
import com.example.baitap.entity.Customer;
import com.example.baitap.exception.ErrorCode;
import com.example.baitap.repository.CustomerRepository;
import jakarta.transaction.Transactional;

public interface CustomerService {
    CustomerResponse create(CustomerCreateRequest request);
    CustomerResponse getById(Long id);
    CustomerResponse update(Long id, CustomerUpdateRequest request);
}
