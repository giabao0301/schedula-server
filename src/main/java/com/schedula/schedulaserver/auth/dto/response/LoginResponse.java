package com.schedula.schedulaserver.auth.dto.response;

import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;

public record LoginResponse (
        String accessToken,
        String refreshToken,
        UserProfileResponse user
) {
}
