package com.fakebook.backend.service.impl;

import com.fakebook.backend.dto.request.LoginRequest;
import com.fakebook.backend.dto.request.RegisterRequest;
import com.fakebook.backend.dto.response.AuthResponse;
import com.fakebook.backend.entity.RefreshToken;
import com.fakebook.backend.entity.User;
import com.fakebook.backend.repository.UserRepository;
import com.fakebook.backend.security.CustomUserDetailsService;
import com.fakebook.backend.security.JwtUtil;
import com.fakebook.backend.security.RefreshTokenService;
import com.fakebook.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Tên đăng nhập này đã được sử dụng");
        }
        
        String email = request.getEmail();
        if (email != null && email.trim().isEmpty()) email = null;
        if (email != null && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email này đã được sử dụng");
        }

        String phone = request.getPhone();
        if (phone != null && phone.trim().isEmpty()) phone = null;
        // Phone is no longer unique in the entity, but if we want to enforce it we can check here.
        // For now, let's just make it null if empty.

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(email)
                .phone(phone)
                .gender(request.getGender())
                .build();

        userRepository.save(user);

        // Sau khi đăng ký xong thì login luôn
        return login(new LoginRequest() {{
            setUsername(request.getUsername());
            setPassword(request.getPassword());
        }});
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();

        String jwtToken = jwtUtil.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken.getToken())
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        return refreshTokenService.findByToken(refreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                    String token = jwtUtil.generateToken(userDetails);
                    return AuthResponse.builder()
                            .token(token)
                            .refreshToken(refreshToken)
                            .id(user.getId())
                            .username(user.getUsername())
                            .fullName(user.getFullName())
                            .avatarUrl(user.getAvatarUrl())
                            .build();
                })
                .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ"));
    }

    @Override
    public AuthResponse getCurrentUser() {
        String username = com.fakebook.backend.util.SecurityUtils.getCurrentUserUsername();
        if (username == null) throw new RuntimeException("Chưa đăng nhập");
        User user = userRepository.findByUsername(username).orElseThrow();
        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
}
