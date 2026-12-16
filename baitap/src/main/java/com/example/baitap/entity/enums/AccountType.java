package com.example.baitap.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountType {
    PAYMENT("Tài khoản thanh toán"),
    SAVING("Tài khoản tiết kiệm");
    private final String description;

}
