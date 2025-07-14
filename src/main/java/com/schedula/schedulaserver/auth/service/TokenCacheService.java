package com.schedula.schedulaserver.auth.service;

public interface TokenCacheService {
    void cacheToken(String token, String email, long ttlInMinutes);
    String getEmailByToken(String email);
    boolean isTokenValid(String token);
    void deleteToken(String token);
}
