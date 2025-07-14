package com.schedula.schedulaserver.auth.service.impl;

import com.schedula.schedulaserver.auth.service.TokenCacheService;
import com.schedula.schedulaserver.commons.service.BaseRedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TokenCacheServiceImpl implements TokenCacheService {

    private final BaseRedisService baseRedisService;
    private static final String TOKEN_PREFIX = "verify:";

    @Override
    public void cacheToken(String token, String email, long ttlInMinutes) {
        String key = TOKEN_PREFIX + token;
        baseRedisService.set(key, email);
        baseRedisService.setTimeToLive(key, ttlInMinutes, TimeUnit.MINUTES);
    }

    @Override
    public String getEmailByToken(String token) {
        Object email = baseRedisService.get(TOKEN_PREFIX + token);
        return email != null ? email.toString() : null;
    }

    @Override
    public boolean isTokenValid(String token) {
        return baseRedisService.get(TOKEN_PREFIX + token) != null;
    }

    @Override
    public void deleteToken(String token) {
        baseRedisService.delete(TOKEN_PREFIX + token);
    }
}
