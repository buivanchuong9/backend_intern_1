package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.AccountType;
import jakarta.validation.constraints.NotNull;

public record AccountCreateRequest(
        @NotNull(message = "Khách hàng không được để trống")
        Long customerId,

        @NotNull(message = "Loại tài khoản không được để trống")
        AccountType accountType
) {}
