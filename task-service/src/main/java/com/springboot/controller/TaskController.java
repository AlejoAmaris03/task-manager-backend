package com.springboot.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.NewTaskDTO;
import com.springboot.dto.ProjectStatisticsDTO;
import com.springboot.dto.TaskResponseDTO;
import com.springboot.model.Task;
import com.springboot.service.TaskService;
import com.springboot.wrapper.TaskOverviewWrapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/task")

public class TaskController {
    @Autowired
    private TaskService taskService;

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable String id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/projects/{id}/statistics")
    public ResponseEntity<ProjectStatisticsDTO> getStatistics(@PathVariable String id) {
        return ResponseEntity.ok(taskService.getStatistics(id));
    }

    @GetMapping("/overview/projects/{projectId}")
    public ResponseEntity<List<TaskOverviewWrapper>> getTasksOverviews(@PathVariable String projectId) {
        return ResponseEntity.ok(taskService.getTasksOverviews(projectId));
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> saveTask(@Valid @RequestBody NewTaskDTO task) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(taskService.saveTask(task));
    }
    @PutMapping("/{id}/update")
    public ResponseEntity<TaskResponseDTO> updateTask(@PathVariable String id, @Valid @RequestBody NewTaskDTO task) {
        return ResponseEntity.ok(taskService.updateTask(id, task));
    }

    @PutMapping("/{id}/update-status/{status}")
    public ResponseEntity<TaskResponseDTO> updateStatus(@PathVariable String id, @PathVariable Integer status) {
        return ResponseEntity.ok(taskService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<TaskResponseDTO> deleteTask(@PathVariable String id) {
        return ResponseEntity.ok(taskService.deleteTask(id));
    }
    
    @DeleteMapping("/projects/{projectId}/delete")
    public ResponseEntity<TaskResponseDTO> deleteTasksByProjectId(@PathVariable String projectId) {
        return ResponseEntity.ok(taskService.deleteTasksByProjectId(projectId));
    }
}
