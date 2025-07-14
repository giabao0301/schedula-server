package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class TokenGenerationException extends BaseProblemException {

    public TokenGenerationException(String tokenType) {
        super("Failed to generate %s".formatted(tokenType));
    }

    @Override
    public String getTitle() {
        return "Token Generation Error";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    @Override
    public String getType() {
        return "token-generation-error";
    }
}
