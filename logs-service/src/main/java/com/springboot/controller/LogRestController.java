package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.LogResponseDTO;
import com.springboot.dto.NewLogDTO;
import com.springboot.service.LogService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/log")

public class LogRestController {
    @Autowired
    private LogService logService;

    @PostMapping("/save")
    public ResponseEntity<LogResponseDTO> saveLog(@Valid @RequestBody NewLogDTO log) {
        return ResponseEntity.ok(logService.saveLog(log));
    }

    @DeleteMapping("/projects/{projectId}/delete")
    public ResponseEntity<LogResponseDTO> deleteLogsByProjectId(@PathVariable String projectId) {
        return ResponseEntity.ok(logService.deleteLogsByProjectId(projectId));
    }
}
