package com.example.baitap.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "Tài khoản nguồn không được để trống")
        String sourceAccountNumber,

        @NotBlank(message = "Tài khoản đích không được để trống")
        String destinationAccountNumber,

        @NotNull(message = "Số tiền không được để trống")
        @Positive(message = "Số tiền phải lớn hơn 0") 
        @Digits(integer= 17, fraction = 2, message = "Số tiền tối đa 2 chữ số thập phân")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung tối đa 255 ký tự")
        String description
) {}
