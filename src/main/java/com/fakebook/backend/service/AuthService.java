package com.fakebook.backend.service;

import com.fakebook.backend.dto.request.LoginRequest;
import com.fakebook.backend.dto.request.RegisterRequest;
import com.fakebook.backend.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    AuthResponse getCurrentUser();
}
