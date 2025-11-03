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

public class NewLogDTO {
    @NotBlank(message = "Project ID is required")
    private String projectId;

    @NotNull(message = "User is required")
    @Valid
    private ProjectMemberInfoDTO user;

    @NotBlank(message = "Action is required")
    private String action;
}
