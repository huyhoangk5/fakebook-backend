package com.fakebook.backend.controller;

import com.fakebook.backend.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @GetMapping("/health")
    public ApiResponse<Map<String, String>> healthCheck() {
        String dbStatus = "OK";
        try {
            jdbcTemplate.execute("SELECT 1");
        } catch (Exception e) {
            dbStatus = "Error: " + e.getMessage();
        }

        String redisStatus = "OK";
        try {
            redisTemplate.opsForValue().set("test_key", "connected");
            redisTemplate.opsForValue().get("test_key");
        } catch (Exception e) {
            redisStatus = "Error: " + e.getMessage();
        }

        return ApiResponse.<Map<String, String>>builder()
                .success(true)
                .message("Hệ thống hoạt động bình thường")
                .data(Map.of(
                    "database", dbStatus,
                    "redis", redisStatus
                ))
                .build();
    }
}
