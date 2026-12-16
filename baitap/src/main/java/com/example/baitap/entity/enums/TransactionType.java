package com.example.baitap.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TransactionType {
    DEPOSIT("Nạp tiền"),
    WITHDRAW("Rút tiền"),
    TRANSFER("Chuyển tiền");
    private final String description;
}
