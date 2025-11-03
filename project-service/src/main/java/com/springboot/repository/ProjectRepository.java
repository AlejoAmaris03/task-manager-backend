package com.springboot.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.springboot.model.Project;

@Repository

public interface ProjectRepository extends JpaRepository<Project, String> {
    public Optional<Project> findByName(String name);

    @Query(
    """
        SELECT p
        FROM Project p
        WHERE p.id != ?1 AND p.name = ?2
    """)
    public Optional<Project> findByNameExcludingOneById(String id, String name);
}
