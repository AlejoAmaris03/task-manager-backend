package com.springboot.dto;

import java.time.LocalDateTime;
import org.hibernate.validator.constraints.Range;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class NewProjectMembersDTO {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Project ID is required")
    private String projectId;

    @NotNull(message = "Role is required")
    @Range(min = 1, max = 2, message = "Role is invalid")
    private Integer role;

    private LocalDateTime createdAt;
}
