package com.springboot.model;

import java.time.LocalDate;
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

public class Task {
    @Id
    private String id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = true, length = 400)
    private String description;

    @Column(nullable = false)
    private Integer priority; // 1 - 3

    @Column(nullable = false)
    private Integer status; // 1 - 3

    @Column(nullable = true)
    private LocalDate startDate;

    @Column(nullable = true)
    private LocalDate endDate;

    @Column(nullable = false)
    private String assigneeId;

    @Column(nullable = false)
    private String projectId;
}
