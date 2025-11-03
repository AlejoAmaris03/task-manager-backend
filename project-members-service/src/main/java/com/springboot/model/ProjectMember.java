package com.springboot.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProjectMember {
    @EmbeddedId
    private ProjectMemberId id;

    @Column(nullable = false)
    private Integer role;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
}
