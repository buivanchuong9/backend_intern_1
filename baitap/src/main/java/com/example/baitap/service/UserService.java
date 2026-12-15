package com.example.baitap.service;

import com.example.baitap.dto.request.UserCreationRequest;
import com.example.baitap.entity.user;
import com.example.baitap.entity.user;
import com.example.baitap.repository.userRepository;
import org.springframework.stereotype.Service;
// import autowired
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class UserService {
    @Autowired
    private userRepository userRepository;

    public user createRequest(UserCreationRequest request) {
        user user = new user();

        user.setName(request.getName());
        user.setPassword(request.getPassword());
        user.setFirstname(request.getFirstname());
        user.setLastname(request.getLastname());
        user.setDob(request.getDob());


        userRepository.save(user);
        return user;
    }
}
