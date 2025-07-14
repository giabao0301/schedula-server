package com.schedula.schedulaserver.user.dto.response;

import java.util.Set;

public record UserProfileResponse(
        String id,
        String email,
        String username,
        String fullName,
        String country,
        String timeZone,
        Boolean active,
        Set<String> roles
) {
}
