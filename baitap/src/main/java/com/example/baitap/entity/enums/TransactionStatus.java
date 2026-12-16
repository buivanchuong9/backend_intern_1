package com.example.baitap.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TransactionStatus {
    PENDING("Đang chờ xử lý"),
    SUCCESS("Giao dịch thành công"),
    FAILED("Giao dịch thất bại");
    private final String description;
}
