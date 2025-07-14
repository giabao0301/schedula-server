package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public abstract class BaseProblemException extends RuntimeException {
    protected BaseProblemException(String message) {
        super(message);
    }

    public abstract String getTitle();

    public abstract HttpStatus getStatus();

    public abstract String getType();
}
