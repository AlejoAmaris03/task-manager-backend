package com.springboot.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class NewCommentDTO {
    @NotBlank(message = "Project ID is required")
    private String projectId;
    
    @NotBlank(message = "Task ID is required")
    private String taskId;

    @NotNull(message = "User is required")
    @Valid
    private UserDTO user;

    @NotBlank(message = "Comment is required")
    private String comment;
}
