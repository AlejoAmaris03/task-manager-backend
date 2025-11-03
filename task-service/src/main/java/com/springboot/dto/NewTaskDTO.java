package com.springboot.dto;

import java.time.LocalDate;

import org.hibernate.validator.constraints.Range;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class NewTaskDTO {
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 100, message = "Title length must be between 1-100")
    private String title;

    @Size(min = 1, max = 400, message = "Description length must be between 1-400")
    private String description;

    @NotNull(message = "Priority is required")
    @Range(min = 1, max = 3, message = "Priority not valid")
    private Integer priority;

    @NotNull(message = "Status is required")
    @Range(min = 1, max = 3, message = "Status not valid")
    private Integer status;

    private LocalDate startDate;
    private LocalDate endDate;

    @NotBlank(message = "Assignee ID is required")
    private String assigneeId;

    @NotBlank(message = "Project ID is required")
    private String projectId;
}
