package com.example.baitap.service;

import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.DepositRequest;
import com.example.baitap.dto.request.TransactionSearchRequest;
import com.example.baitap.dto.request.TransferRequest;
import com.example.baitap.dto.request.WithdrawRequest;
import com.example.baitap.dto.response.TransactionResponse;
import org.springframework.data.domain.Pageable;

public interface TransactionService {
    TransactionResponse deposit(DepositRequest request);
    TransactionResponse withdraw(WithdrawRequest request);
    TransactionResponse transfer(TransferRequest request);
    TransactionResponse getById(Long id);
    PageResponse<TransactionResponse> search(TransactionSearchRequest request, Pageable pageable);
    PageResponse<TransactionResponse> getAccountHistory(Long accountId, Pageable pageable);
}
