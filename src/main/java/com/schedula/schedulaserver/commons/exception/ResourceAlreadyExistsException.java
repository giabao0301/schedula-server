package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class ResourceAlreadyExistsException extends BaseProblemException {

    public ResourceAlreadyExistsException(String resourceName, String fieldName, String fieldValue) {
        super("%s already exists with %s: '%s'".formatted(resourceName, fieldName, fieldValue));
    }

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    @Override
    public String getTitle() {
        return "Resource already exists";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }

    @Override
    public String getType() {
        return "resource-already-exists";
    }
}
