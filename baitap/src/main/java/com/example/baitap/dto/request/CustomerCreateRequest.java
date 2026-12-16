package com.example.baitap.dto.request;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CustomerCreateRequest (
    @NotBlank(message = "Họ tên không được để trống")
    String fullName,

    LocalDate dateOfBirth,

    @NotBlank(message = "Số CCCD không được để trống")
    String nationalId,

    @NotBlank(message = "Số điện thoại không được để trống")
    String phone,

    @Email(message = "Email không đúng định dạng")
    String email,

    String address

) {}

