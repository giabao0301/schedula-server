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
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@Profile(ProfileConstant.DEVELOPMENT)
public class GlobalExceptionHandler {

    private final ProblemProperties problemProperties;

    @ExceptionHandler(BaseProblemException.class)
    ProblemDetail handleBaseProblemException(BaseProblemException e) {
        log.warn("Handled problem exception: {}", e.getMessage());
        return ProblemDetailsBuilder.statusAndDetail(e.getStatus(), e.getMessage())
                .type(getProblemDetailUri(e.getType()))
                .title(e.getTitle())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail accessDeniedExceptionHandler(AccessDeniedException e) {
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.FORBIDDEN, e.getMessage())
                .type(getProblemDetailUri("access-denied"))
                .title("Access Denied")
                .build();
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail authenticationExceptionHandler(AuthenticationException e) {
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.UNAUTHORIZED, e.getMessage())
                .type(getProblemDetailUri("authentication-error"))
                .title("Authentication Error")
                .build();
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    ProblemDetail noHandlerFoundExceptionHandler(NoHandlerFoundException e) {
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.NOT_FOUND, e.getMessage())
                .type(getProblemDetailUri("not-found"))
                .title("Endpoint Not Found")
                .build();
    }

    @ExceptionHandler(BindException.class)
    ProblemDetail bindExceptionHandler(BindException e) {
        Map<String, ViolationError> violations = new HashMap<>();

        for (var error : e.getBindingResult().getFieldErrors()) {
            if (violations.containsKey(error.getField())) {
                violations.get(error.getField()).messages().add(error.getDefaultMessage());
            } else {
                violations.put(
                        error.getField(),
                        new ViolationError(error.getField(),
                                List.of(Optional.ofNullable(error.getDefaultMessage())
                                        .orElse("This field is not valid"))
                        )
                );
            }
        }

        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.BAD_REQUEST, "Validation error on request object")
                .type(getProblemDetailUri("validation-error"))
                .title("Validation error")
                .violations(new ArrayList<>(violations.values()))
                .build();
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleGlobalException(Exception e) {
        log.error("Stack trace of Internal Server Error", e);
        return ProblemDetailsBuilder.statusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage())
                .type(getProblemDetailUri("internal-server-error"))
                .title("Internal Server Error")
                .build();
    }

    private URI getProblemDetailUri(String path) {
        return URI.create(problemProperties.getBaseUrl() + path);
    }
}
