package com.springboot.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Project {
    @Id
    private String id;

    @Column(nullable = false)
    private String name;
    
    @Column(nullable = true)
    private String description;
    
    @Column(nullable = true)
    private LocalDate startDate;
    
    @Column(nullable = true)
    private LocalDate endDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
