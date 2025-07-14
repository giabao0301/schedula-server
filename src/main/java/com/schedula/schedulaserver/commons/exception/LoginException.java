package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class LoginException extends BaseProblemException {

    public LoginException(String message) {
        super(message);
    }

    @Override
    public String getTitle() {
        return "Login Error";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }

    @Override
    public String getType() {
        return "login-error";
    }
}
