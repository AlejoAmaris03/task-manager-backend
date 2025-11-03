package com.springboot.handler;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

        ErrorResponse errorResponse = ErrorResponse
            .builder()
            .message(ex.getMessage())
            .status(ex.getStatus().getReasonPhrase())
            .build();

        return ResponseEntity
            .status(ex.getStatus())
            .body(errorResponse);
    }
    
    // Handle custom @Valid exception
    @SuppressWarnings("null")
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.error("Fields validation error: {}", ex.getMessage());
        
        List<ValidationError> validationErrors = new ArrayList<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            validationErrors.add(new ValidationError(
                error.getField(), 
                error.getDefaultMessage(), 
                error.getRejectedValue() != null ? error.getRejectedValue().toString() : null)
            );
        });

        ErrorResponse errorResponse = new ErrorResponse(
            "Validation failed for " + ex.getBindingResult().getErrorCount() + " field(s)",
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            validationErrors);

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(errorResponse);
    }

    // Handle other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse
            .builder()
            .message("An unexpeceted error ocurred. Please try again.")
            .status(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .build();

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(error);
    }
}
