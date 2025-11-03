package com.springboot.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class NewUserDTO {
    @NotBlank(message = "Name is required")
    @Size(min = 0, max = 25, message = "Name length must be between 0-25")
    private String name;

    @NotBlank(message = "Surname is required")
    @Size(min = 0, max = 25, message = "Surname length must be between 0-25")
    private String surname;

    @NotBlank(message = "Email is required")
    @Size(min = 5, max = 60, message = "Email length must be between 5-60")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Email is not valid")
    @Email(message = "Email not valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 0, max = 25, message = "Password length must be between 0-25")
    private String password;
}
