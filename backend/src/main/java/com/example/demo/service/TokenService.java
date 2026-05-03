// src/main/java/com/example/demo/service/TokenService.java
package com.example.demo.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private final Map<String, String> tokenStore = new ConcurrentHashMap<>();

    public String generateToken(String userId) {
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, userId);
        return token;
    }

    public Optional<String> getUserIdByToken(String token) {
        if (token == null) return Optional.empty();
        return Optional.ofNullable(tokenStore.get(token));
    }

    public void revokeToken(String token) {
        tokenStore.remove(token);
    }

    // 新增：从 Authorization 头解析并返回 userId（支持 "Bearer <token>"）
    public Optional<String> getUserIdFromAuthorization(String authorization) {
        if (authorization == null || authorization.isEmpty()) return Optional.empty();
        String token = authorization;
        if (authorization.toLowerCase().startsWith("bearer ")) {
            token = authorization.substring(7).trim();
        }
        return getUserIdByToken(token);
    }
}
