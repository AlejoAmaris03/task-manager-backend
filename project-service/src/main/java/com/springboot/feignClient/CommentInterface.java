package com.springboot.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("COMMENT-SERVICE")

public interface CommentInterface {
    @DeleteMapping("/comment/projects/{projectId}/delete")
    public ResponseEntity<?> deleteCommentsByProjectId(@PathVariable String projectId);
}
