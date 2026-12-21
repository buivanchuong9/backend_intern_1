package com.example.baitap.service;

import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.CustomerCreateRequest;
import com.example.baitap.dto.request.CustomerSearchRequest;
import com.example.baitap.dto.request.CustomerUpdateRequest;
import com.example.baitap.dto.response.CustomerResponse;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    CustomerResponse create(CustomerCreateRequest request);
    CustomerResponse getById(Long id);
    CustomerResponse update(Long id, CustomerUpdateRequest request);
    void delete(Long id);
    PageResponse<CustomerResponse> search(CustomerSearchRequest request, Pageable pageable);
}
