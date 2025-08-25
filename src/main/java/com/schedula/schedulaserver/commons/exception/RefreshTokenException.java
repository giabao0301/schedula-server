package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class RefreshTokenException extends BaseProblemException {

    public RefreshTokenException(String message) {
        super(message);
    }

    @Override
    public String getTitle() {
        return "Refresh Token Error";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }

    @Override
    public String getType() {
        return "refresh-token-error";
    }
}