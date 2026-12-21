package com.example.baitap.mapper;

import com.example.baitap.dto.response.AccountResponse;
import com.example.baitap.dto.response.BalanceResponse;
import com.example.baitap.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomer().getId(),
                account.getCustomer().getFullName(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }

    public BalanceResponse toBalanceResponse(Account account) {
        return new BalanceResponse(
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus()
        );
    }
}
