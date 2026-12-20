package com.example.hotswap.pricing.web;

import com.example.hotswap.pricing.application.UnknownStrategyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(UnknownStrategyException.class)
    ProblemDetail handleUnknownStrategy(final UnknownStrategyException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
