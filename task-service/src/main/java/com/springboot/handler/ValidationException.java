package com.springboot.handler;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter

public class ValidationException extends RuntimeException  {
    private String message;
    private HttpStatus status;

    public ValidationException(String message, HttpStatus status) {
        super(message);
        this.message = message;
        this.status = status;
    }
}
