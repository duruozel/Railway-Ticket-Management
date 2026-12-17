package com.duru.railway.business;

import java.util.List;

import com.duru.railway.dto.RegisterRequest;
import com.duru.railway.dto.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse getByEmail(String email);

    UserResponse createAdmin(RegisterRequest request);

    List<UserResponse> getAdmins();
}
