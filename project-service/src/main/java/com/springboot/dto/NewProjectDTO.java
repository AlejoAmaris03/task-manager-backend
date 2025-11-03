package com.springboot.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class NewProjectDTO {
    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 150, message = "Name length must be between 1-150")
    private String name;

    @Size(min = 1, max = 200, message = "Description length must be between 1-200")
    private String description;

    private LocalDate startDate;
    private LocalDate endDate;

    @NotBlank(message = "Owner ID is required")
    private String userId;
}
