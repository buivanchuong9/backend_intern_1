package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record AccountStatusRequest(
        @NotNull(message = "Trạng thái không được để trống")
        AccountStatus status
) {}
