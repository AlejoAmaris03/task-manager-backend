package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.CommentResponseDTO;
import com.springboot.service.CommentService;

@RestController
@RequestMapping("/comment")

public class CommentRestController {
    @Autowired
    private CommentService commentService;

    @DeleteMapping("/projects/{projectId}/delete")
    public ResponseEntity<CommentResponseDTO> deleteCommentsByProjectId(@PathVariable String projectId) {
        return ResponseEntity.ok(commentService.deleteCommentsByProjectId(projectId));
    }
}
