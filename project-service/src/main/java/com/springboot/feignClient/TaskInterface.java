package com.springboot.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.springboot.dto.ProjectStatisticsDTO;

@FeignClient("TASK-SERVICE")

public interface TaskInterface {
    @GetMapping("/task/projects/{id}/statistics")
    public ResponseEntity<ProjectStatisticsDTO> getStatistics(@PathVariable String id);

    @DeleteMapping("/task/projects/{projectId}/delete")
    public ResponseEntity<?> deleteTasksByProjectId(@PathVariable String projectId);
}
