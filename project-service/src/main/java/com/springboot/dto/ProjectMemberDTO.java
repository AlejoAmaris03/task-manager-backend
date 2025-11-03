package com.springboot.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProjectMemberDTO {
    private String projectId;
    private String userId;
    private Integer role;
    private LocalDateTime createdAt;
}
