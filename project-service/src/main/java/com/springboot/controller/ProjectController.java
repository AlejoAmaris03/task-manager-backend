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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.NewProjectDTO;
import com.springboot.dto.ProjectMemberInfoDTO;
import com.springboot.dto.ProjectResponseDTO;
import com.springboot.dto.ProjectReviewDTO;
import com.springboot.dto.ProjectStatisticsDTO;
import com.springboot.service.ProjectService;
import com.springboot.wrapper.ProjectDetailsWrapper;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/project")

public class ProjectController {
    @Autowired
    private ProjectService projectService;

    @GetMapping("/{id}/details")
    public ResponseEntity<ProjectDetailsWrapper> getProjectDetails(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectDetails(id));
    }

    @GetMapping("/names/users/{id}")
    public ResponseEntity<List<ProjectReviewDTO>> getProjectsNamesByUserId(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectsNamesByUserId(id));
    }

    @GetMapping("/review/users/{id}")
    public ResponseEntity<List<ProjectReviewDTO>> getProjectReviewByUserId(
        @PathVariable String id, @RequestParam(defaultValue = "true") boolean enablePagination) {

        return ResponseEntity.ok(projectService.getProjectReviewByUserId(id, enablePagination));
    }
    
    @GetMapping("/{id}/statistics")
    public ResponseEntity<ProjectStatisticsDTO> getStatistics(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getStatistics(id));
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<ProjectMemberInfoDTO>> getProjectMembers(
        @PathVariable String id, @RequestParam(defaultValue = "name") String orderBy, 
        @RequestParam(defaultValue = "true") Boolean isAscending) {
        
        return ResponseEntity.ok(projectService.getProjectMembers(id, orderBy, isAscending));
    }
    
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> saveProject(@Valid @RequestBody NewProjectDTO project) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(projectService.saveProject(project));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
        @PathVariable String id, @Valid @RequestBody NewProjectDTO project) {
        
        return ResponseEntity.ok(projectService.updateProject(id, project));
    }

    @DeleteMapping("/leave/{projectId}/users/{userId}")
    public ResponseEntity<ProjectResponseDTO> leaveProject(
        @PathVariable String projectId, @PathVariable String userId) {
        
        return ResponseEntity.ok(projectService.leaveProject(projectId, userId));
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ProjectResponseDTO> deleteProject(
        @PathVariable(name = "id") String projectId, @RequestParam String userId) {
            
        return ResponseEntity.ok(projectService.deleteProject(projectId, userId));
    }
}
