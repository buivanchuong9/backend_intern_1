package com.example.baitap.dto.response;

import com.example.baitap.entity.enums.CustomerStatus;
import com.example.baitap.entity.enums.CustomerType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
   Long id,
   String customerCode,
   String fullName,
   LocalDate dateOfBirth,
   String nationalId,
   String phone,
   String email,
   CustomerType customerType,
   String address,
   CustomerStatus status,
   LocalDateTime createdAt,
   LocalDateTime updatedAt
) {}
