package com.example.baitap.service.limit;

import com.example.baitap.entity.Transaction;
import com.example.baitap.entity.enums.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LimitChecker {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private final final List<TransactionType transactionTypes>
}
