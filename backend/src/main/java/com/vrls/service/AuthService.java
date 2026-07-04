package com.vrls.service;

import com.vrls.dto.request.LoginRequest;
import com.vrls.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    void registerUser(String username, String email, String password, String firstName,
                      String lastName, String nationalId, String phoneNumber);
}