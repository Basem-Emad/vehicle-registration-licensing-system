package com.vrls.service;

import com.vrls.dto.request.LoginRequest;
import com.vrls.dto.request.RegisterRequest;
import com.vrls.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    void registerUser(RegisterRequest request);

}