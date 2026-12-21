package com.example.baitap.service;

import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.AccountCreateRequest;
import com.example.baitap.dto.request.AccountSearchRequest;
import com.example.baitap.dto.request.AccountStatusRequest;
import com.example.baitap.dto.response.AccountResponse;
import com.example.baitap.dto.response.BalanceResponse;
import org.springframework.data.domain.Pageable;

public interface AccountService {
    AccountResponse create(AccountCreateRequest request);
    AccountResponse getById(Long id); 
    BalanceResponse getBalance(Long id);
    AccountResponse changeStatus(Long id, AccountStatusRequest request);
    PageResponse<AccountResponse> search(AccountSearchRequest request, Pageable pageable);
    PageResponse<AccountResponse> getByCustomer(Long customerId, Pageable pageable);
}
