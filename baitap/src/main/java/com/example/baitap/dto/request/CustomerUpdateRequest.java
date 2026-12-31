package com.example.baitap.dto.request;

import com.example.baitap.entity.enums.CustomerStatus;
import com.example.baitap.entity.enums.CustomerType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerUpdateRequest( 
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @Past(message = "Ngày sinh phải ở quá khứ")
        LocalDate dateOfBirth,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^\\d{9,15}$", message = "Số điện thoại phải gồm 9 đến 15 chữ số")
        String phone,

        @Email(message = "Email không đúng định dạng")
        @Size(max= 100, message = "Email tối đa 100 ký tự")
        String email,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        /** không gửi thì giữ nguyên trạng thái cũ **/
        CustomerStatus status,

        CustomerType customerType
){}
