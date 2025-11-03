package com.springboot.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.dto.CommentResponseDTO;
import com.springboot.dto.NewCommentDTO;
import com.springboot.model.Comment;
import com.springboot.repository.CommentRepository;

@Service

public class CommentService {
    @Autowired
    private CommentRepository commentRepo;

    public List<Comment> getCommentsByTaskId(String taskId) {
        return commentRepo.findAllByTaskId(taskId);
    }

    public void saveComment(NewCommentDTO comment) {        
        commentRepo.save(new Comment(
            UUID.randomUUID().toString(), 
            comment.getProjectId(),
            comment.getTaskId(), 
            comment.getUser(), 
            comment.getComment(), 
            LocalDateTime.now())
        );
    }

    public CommentResponseDTO deleteCommentsByProjectId(String projectId) {
        commentRepo.deleteAllByProjectId(projectId);
        return new CommentResponseDTO("Comments deleted successfully.");
    }
}
