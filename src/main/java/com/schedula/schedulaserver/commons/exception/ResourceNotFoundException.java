package com.schedula.schedulaserver.commons.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BaseProblemException {

    public ResourceNotFoundException(String resourceName, String fieldName, String fieldValue) {
        super("%s not found with %s: '%s'".formatted(resourceName, fieldName, fieldValue));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }

    @Override
    public String getTitle() {
        return "Resource Not Found";
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }

    @Override
    public String getType() {
        return "resource-not-found";
    }
}
