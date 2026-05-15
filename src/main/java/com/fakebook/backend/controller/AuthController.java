package com.fakebook.backend.controller;

import com.fakebook.backend.dto.ApiResponse;
import com.fakebook.backend.dto.request.LoginRequest;
import com.fakebook.backend.dto.request.RegisterRequest;
import com.fakebook.backend.dto.response.AuthResponse;
import com.fakebook.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Đăng ký tài khoản thành công")
                .data(authService.register(request))
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Đăng nhập thành công")
                .data(authService.login(request))
                .build();
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@RequestBody Map<String, String> request) {
        String token = request.get("refreshToken");
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Làm mới token thành công")
                .data(authService.refreshToken(token))
                .build();
    }

    @org.springframework.web.bind.annotation.GetMapping("/me")
    public ApiResponse<AuthResponse> getMe() {
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .data(authService.getCurrentUser())
                .build();
    }
}
