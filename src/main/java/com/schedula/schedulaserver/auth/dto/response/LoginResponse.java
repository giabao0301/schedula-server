package com.schedula.schedulaserver.auth.dto.response;

import com.schedula.schedulaserver.user.dto.response.UserProfileResponse;

public record LoginResponse(
        TokenResponse tokens,
        UserProfileResponse user
) {
}
