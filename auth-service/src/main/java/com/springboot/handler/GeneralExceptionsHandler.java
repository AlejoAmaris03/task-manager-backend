package com.springboot.handler;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.springboot.dto.ErrorResponse;
import com.springboot.dto.ValidationError;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j

public class GeneralExceptionsHandler {
    // Handle custom ValidationException
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex) {
        log.error("Error: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse
            .builder()
            .message(ex.getMessage())
            .status(ex.getStatus().getReasonPhrase())
            .build();

        return ResponseEntity
            .status(ex.getStatus())
            .body(error);
    }

    // Handle Bad Credential exception
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException ex) {
        log.error("Authentication error: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse
            .builder()
            .message(ex.getMessage())
            .status(HttpStatus.FORBIDDEN.toString())
            .build();

        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(error);
    }

    // Handle custom @Valid exception
    @SuppressWarnings("null")
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.error("Fields validation error: {}", ex.getMessage());

        List<ValidationError> validationErrors = new ArrayList<>();

        ex.getBindingResult().getFieldErrors().forEach(e -> {
            validationErrors.add(new ValidationError(
                e.getField(), 
                e.getDefaultMessage(), 
                e.getRejectedValue() != null ? e.getRejectedValue().toString() : null)
            );
        });

        ErrorResponse error = new ErrorResponse(
            "Validation failed for " + ex.getBindingResult().getErrorCount() + " field(s)", 
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            validationErrors
        );

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(error);
    }
    
    // Handle other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse
            .builder()
            .message("An unexpeceted error ocurred. Please try again.")
            .status(HttpStatus.BAD_REQUEST.toString())
            .build();

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(error);
    }
}
