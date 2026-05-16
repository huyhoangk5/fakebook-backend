package com.fakebook.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OnlineStatusService {

    private final StringRedisTemplate redisTemplate;
    private static final String ONLINE_PREFIX = "user:online:";
    private static final long TTL_MINUTES = 5;

    public void setOnline(Long userId) {
        try {
            redisTemplate.opsForValue().set(ONLINE_PREFIX + userId, "online", TTL_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to set online status in Redis for user {}: {}", userId, e.getMessage());
        }
    }

    public void refreshOnline(Long userId) {
        try {
            redisTemplate.expire(ONLINE_PREFIX + userId, TTL_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to refresh online status in Redis for user {}: {}", userId, e.getMessage());
        }
    }

    public void setOffline(Long userId) {
        try {
            redisTemplate.delete(ONLINE_PREFIX + userId);
        } catch (Exception e) {
            log.warn("Failed to set offline status in Redis for user {}: {}", userId, e.getMessage());
        }
    }

    public boolean isOnline(Long userId) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(ONLINE_PREFIX + userId));
        } catch (Exception e) {
            log.warn("Failed to check online status in Redis for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    public Map<Long, Boolean> getOnlineStatus(List<Long> userIds) {
        return userIds.stream().collect(Collectors.toMap(
                id -> id,
                this::isOnline
        ));
    }
}
