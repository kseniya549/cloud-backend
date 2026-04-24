package ru.netology.cloudbackend.service;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStorage {
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public void save(String token, Long userId) {
        tokens.put(token, userId);
    }

    public Long getUserId(String token) {
        return tokens.get(token);
    }

    public void remove(String token) {
        tokens.remove(token);
    }
    public void invalidate(String token) {
        tokens.remove(token);
    }
}