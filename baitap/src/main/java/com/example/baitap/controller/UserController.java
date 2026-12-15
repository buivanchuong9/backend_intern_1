package com.example.baitap.controller;

import com.example.baitap.dto.request.UserCreationRequest;
import com.example.baitap.entity.user;
import com.example.baitap.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // lombok tu sinh cho constructor cho field final
public class UserController {
    private UserService userService;
    @PostMapping("/users")
    user createUser(@RequestBody UserCreationRequest request) {
        return userService.createRequest(request);
    }
}
