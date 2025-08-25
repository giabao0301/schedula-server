package com.schedula.schedulaserver.auth.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
