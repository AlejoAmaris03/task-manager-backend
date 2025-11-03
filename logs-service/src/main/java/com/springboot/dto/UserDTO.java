package com.springboot.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserDTO {
    @NotBlank(message = "ID is required")
    private String id;

    @NotBlank(message = "Full name is required")
    private String fullName;
}
