package com.dev.MindTrack.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RedisController {

    private final StringRedisTemplate redisTemplate;

    @GetMapping("/test/redis")
    public String testRedis() {

        redisTemplate.opsForValue().set("mindtrack:test", "hello");

        return redisTemplate.opsForValue().get("mindtrack:test");
    }

}
