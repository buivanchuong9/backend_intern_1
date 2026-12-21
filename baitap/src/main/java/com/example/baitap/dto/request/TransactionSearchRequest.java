package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.TransactionType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record TransactionSearchRequest(
        TransactionType type,
        String accountNumber, 
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
) {}
