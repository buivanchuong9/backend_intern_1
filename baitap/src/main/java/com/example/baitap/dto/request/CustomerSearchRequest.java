package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.CustomerStatus;

public record CustomerSearchRequest(
        String customerCode,
        String fullName,
        String nationalId,
        String phone,
        CustomerStatus status
) { }
