package com.example.baitap.controller;

import com.example.baitap.common.ApiResponse;
import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.AccountCreateRequest;
import com.example.baitap.dto.request.AccountSearchRequest;
import com.example.baitap.dto.request.AccountStatusRequest;
import com.example.baitap.dto.response.AccountResponse;
import com.example.baitap.dto.response.BalanceResponse;
import com.example.baitap.service.AccountService;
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
public class AccountController {
    private final AccountService accountService;

    @PostMapping("/accounts")
    public ResponseEntity<ApiResponse<AccountResponse>> create(@Valid @RequestBody AccountCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(accountService.create(request))); 
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<ApiResponse<AccountResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.getById(id)));
    }
    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.getBalance(id)));
    }

    @PatchMapping("/accounts/{id}/status") 
    public ResponseEntity<ApiResponse<AccountResponse>> changeStatus(
            @PathVariable Long id, @Valid @RequestBody AccountStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.changeStatus(id, request)));
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<PageResponse<AccountResponse>>> search(
            AccountSearchRequest request,
            @PageableDefault(size =10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(accountService.search(request, pageable)));
    }

    @GetMapping("/customers/{customerId}/accounts")
    public ResponseEntity<ApiResponse<PageResponse<AccountResponse>>> getByCustomer(
            @PathVariable Long customerId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.ok(ApiResponse.ok(accountService.getByCustomer(customerId, pageable)));
    }
}
