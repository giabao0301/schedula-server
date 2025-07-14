package com.schedula.schedulaserver.auth.event;

public record UserVerificationEvent (
        String email,
        String name,
        String token
) {
}
