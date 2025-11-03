package com.springboot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter

public class ValidationError {
    private String message;
    private String field;
    private String rejectedValue;
}
