package com.example.baitap.controller;

import com.example.baitap.common.ApiResponse;
import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.DepositRequest;
import com.example.baitap.dto.request.TransactionSearchRequest;
import com.example.baitap.dto.request.TransferRequest;
import com.example.baitap.dto.request.WithdrawRequest;
import com.example.baitap.dto.response.TransactionResponse;
import com.example.baitap.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping("/transactions/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(@Valid @RequestBody DepositRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(transactionService.deposit(request)));
    }
    @PostMapping("/transactions/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(@Valid @RequestBody WithdrawRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(transactionService.withdraw(request)));
    }

    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(transactionService.transfer(request)));
    }

    @GetMapping("/transactions/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(transactionService.getById(id)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> search(
            TransactionSearchRequest request,
            @PageableDefault(size=10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.ok(ApiResponse.ok(transactionService.search(request, pageable)));
    }
    @GetMapping("/accounts/{id}/transactions")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> getAccountHistory(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(transactionService.getAccountHistory(id, pageable)));
    }
}
