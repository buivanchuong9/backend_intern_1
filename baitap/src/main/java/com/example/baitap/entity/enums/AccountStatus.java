package com.example.baitap.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountStatus {
    ACTIVE("Đang hoạt động"),
    LOCKED("Bị khóa"),
    CLOSED("Đã đóng");
    private final String description;

    public boolean isActive() {
        return this == ACTIVE;
    }
}
