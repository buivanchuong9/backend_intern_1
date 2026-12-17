package com.example.baitap.service;

import com.example.baitap.dto.request.CustomerCreateRequest;
import com.example.baitap.dto.response.CustomerResponse;
import com.example.baitap.repository.CustomerRepository;

public interface CustomerService {
    CustomerResponse create(CustomerCreateRequest request);
    CustomerResponse getById(Long id);
}
