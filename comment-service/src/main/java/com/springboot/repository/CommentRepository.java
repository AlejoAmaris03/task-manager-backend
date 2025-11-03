package com.springboot.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.springboot.model.Comment;

@Repository

public interface CommentRepository extends MongoRepository<Comment, String> {
    public List<Comment> findAllByTaskId(String taskId);
    public void deleteAllByProjectId(String projectId);
}
