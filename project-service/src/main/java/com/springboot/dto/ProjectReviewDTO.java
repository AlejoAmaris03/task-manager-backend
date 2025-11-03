package com.springboot.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ProjectReviewDTO {
    private String id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<String> ownersNames; 
    private Integer members; 
    private LocalDateTime createdAt;
}
