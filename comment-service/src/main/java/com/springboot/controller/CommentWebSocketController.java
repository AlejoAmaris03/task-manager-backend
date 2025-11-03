package com.springboot.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import com.springboot.dto.NewCommentDTO;
import com.springboot.model.Comment;
import com.springboot.service.CommentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j

public class CommentWebSocketController {
    @Autowired
    private CommentService commentService;

    @MessageMapping("/tasks/{taskId}")
    @SendTo("/topic/comments")
    public List<Comment> getCommentsByTaskId(@DestinationVariable String taskId) {
        return commentService.getCommentsByTaskId(taskId);
    }

    @MessageMapping("/save")
    @SendTo("/topic/comments")
    public List<Comment> saveComment(@Valid @Payload NewCommentDTO comment) {
        log.info("Received new comment from {}", comment.getUser().getFullName());

        commentService.saveComment(comment);
        return commentService.getCommentsByTaskId(comment.getTaskId());
    }
}
