package com.cropmanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(
            ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(
            ResourceNotFoundException ex) {

        return ApiError.builder()
                .timestamp(LocalDateTime.now())
                .message(ex.getMessage())
                .status(404)
                .build();
    }

    @ExceptionHandler(
            BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleBadRequest(
            BadRequestException ex) {

        return ApiError.builder()
                .timestamp(LocalDateTime.now())
                .message(ex.getMessage())
                .status(400)
                .build();
    }

    @ExceptionHandler(BidNotAllowedException.class)
    public ResponseEntity<ApiError> handleBidNotAllowed(
            BidNotAllowedException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        ApiError.builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.CONFLICT.value())
                                .message(ex.getMessage())
                                .build()
                );
    }

}