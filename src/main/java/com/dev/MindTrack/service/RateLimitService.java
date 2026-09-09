package com.dev.MindTrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_SECONDS = 60;


    public boolean isAllowed(String username) {

        String key = "mindtrack:ratelimit:ai:" + username;

        Long requestCount = redisTemplate.opsForValue().increment(key);

        if (requestCount == 1) {
            redisTemplate.expire(
                    key,
                    Duration.ofSeconds(WINDOW_SECONDS)
            );
        }

        return requestCount <= MAX_REQUESTS;
    }




}
