package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class RegistrationException extends BaseProblemException {

    public RegistrationException(String message) {
        super(message);
    }

    @Override
    public String getTitle() {
        return "Registration Error";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }

    @Override
    public String getType() {
        return "registration-error";
    }
}
