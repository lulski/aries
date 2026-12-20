package com.lulski.aries.blog.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.lulski.aries.blog.shared.dto.ServerErrorResponse;
import com.lulski.aries.blog.shared.dto.ServerResponse;

import reactor.core.publisher.Mono;

/**
 * Exception handling owned by the user module. Lives here rather than in the
 * shared {@code GlobalExceptionHandler} so that {@code shared} never depends on
 * {@code user}.
 */
@ControllerAdvice
class UserExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserExceptionHandler.class);

    /**
     * userNotFound handler.
     *
     * @param e       the thrown exception
     * @param request the submitted request
     * @return ResponseEntity detailing the error
     */
    @ExceptionHandler(UserNotFoundException.class)
    public Mono<ResponseEntity<ServerResponse<?>>> userNotFound(
        UserNotFoundException e, ServerHttpRequest request) {
        LOGGER.error("Can't find username " + request.getMethod() + " " + request.getPath());
        var username =
            request
                .getAttributes()
                .get("org.springframework.web.reactive.HandlerMapping.uriTemplateVariables")
                .toString();
        ServerErrorResponse errorResponse =
            new ServerErrorResponse(
                e.getMessage(), username + " doesn't exist", HttpStatus.NOT_FOUND.value());

        return Mono.just(ResponseEntity.unprocessableContent().body(errorResponse));
    }
}
