package com.springboot.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.springboot.model.Task;

@Repository

public interface TaskRepository extends JpaRepository<Task, String> {
    public List<Task> findAllByProjectId(String id);
    public Optional<Task> findTaskByProjectIdAndTitle(String projectId, String title);
    public void deleteAllByProjectId(String projectId);

    @Query(
    """
        SELECT t
        FROM Task t
        WHERE t.id != ?1 AND t.projectId = ?2 AND t.title = ?3
    """)
    public Optional<Task> findTaskByProjectIdAndTitleExcludingOneById(String id, String projectId, String title);
}
