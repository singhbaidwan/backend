package com.aegis.aegis.exception;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        // do not leak stack traces to clients
        return ResponseEntity.status(500).body(java.util.Map.of("error", "internal_error", "message", "internal server error"));
    }
}

