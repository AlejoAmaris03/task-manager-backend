package com.springboot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserProfileInfoDTO {
    @NotBlank(message = "Name is required") 
    @Size(min = 0, max = 25, message = "Name length must be between 0-25")
    private String name;

    @NotBlank(message = "Name is required") 
    @Size(min = 0, max = 25, message = "Surname length must be between 0-25")
    private String surname;

    @NotBlank(message = "Token is required") 
    private String token;
}
