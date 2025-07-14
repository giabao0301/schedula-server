package com.schedula.schedulaserver.commons.exception;

import com.schedula.schedulaserver.commons.constants.ProfileConstant;
import com.schedula.schedulaserver.commons.properties.ProblemProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@Profile(ProfileConstant.PRODUCTION)
class ProdExceptionHandler {

    private final ProblemProperties problemProperties;

    @ExceptionHandler(BaseProblemException.class)
    ProblemDetail handleBaseProblemException(BaseProblemException e, WebRequest request) {
        log.warn("Handled problem exception: {}", e.getMessage());

        return ProblemDetailsBuilder.statusAndDetail(e.getStatus(), e.getMessage())
                .title(e.getTitle())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDeniedException(AccessDeniedException e, WebRequest request) {
        log.warn("Access denied: {}", e.getMessage());

        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.FORBIDDEN, "Access is denied")
                .title("Access Denied")
                .build();
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail handleAuthenticationException(AuthenticationException e, WebRequest request) {
        log.warn("Authentication error: {}", e.getMessage());
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.UNAUTHORIZED, "Authentication failed")
                .title("Authentication Error")
                .build();
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    ProblemDetail handleNoHandlerFoundException(NoHandlerFoundException e, WebRequest request) {
        log.info("Endpoint not found: {}", e.getRequestURL());
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.NOT_FOUND, "The endpoint does not exist")
                .title("Endpoint Not Found")
                .build();
    }

    @ExceptionHandler(BindException.class)
    ProblemDetail handleBindException(BindException e, WebRequest request) {
        log.info("Validation error: {}", e.getMessage());

        Map<String, ViolationError> violations = new HashMap<>();
        for (var error : e.getBindingResult().getFieldErrors()) {
            if (violations.containsKey(error.getField())) {
                violations.get(error.getField()).messages().add(error.getDefaultMessage());
            } else {
                violations.put(
                        error.getField(),
                        new ViolationError(error.getField(),
                                new ArrayList<>(List.of("This field is not valid"))
                        )
                );
            }
        }

        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed")
                .title("Validation Error")
                .violations(new ArrayList<>(violations.values()))
                .build();
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleGlobalException(Exception e, WebRequest request) {
        log.error("Internal Server Error: {}", e.getMessage());
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred")
                .title("Internal Server Error")
                .build();
    }
}
