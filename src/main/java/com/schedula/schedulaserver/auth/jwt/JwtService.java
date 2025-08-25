package com.schedula.schedulaserver.auth.jwt;

import com.schedula.schedulaserver.user.User;

import java.time.Duration;

public interface JwtService {
    String generateAccessToken(User user, Duration expiration);
    String generateRefreshToken(User user, Duration expiration);
    boolean verifyToken(String token);
    String extractSubjectFromToken(String token);
}
