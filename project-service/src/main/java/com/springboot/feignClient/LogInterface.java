package com.springboot.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.springboot.dto.NewLogDTO;
import jakarta.validation.Valid;

@FeignClient("LOGS-SERVICE")

public interface LogInterface {
    @PostMapping("/log/save")
    public ResponseEntity<?> saveLog(@Valid NewLogDTO log);

    @DeleteMapping("/log/projects/{projectId}/delete")
    public ResponseEntity<?> deleteLogsByProjectId(@PathVariable String projectId);
}
