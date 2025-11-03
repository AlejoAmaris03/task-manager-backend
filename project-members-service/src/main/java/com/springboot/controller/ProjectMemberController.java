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
import com.springboot.dto.NewProjectMemberList;
import com.springboot.dto.ProjectMemberDTO;
import com.springboot.dto.ProjectMemberResponseDTO;
import com.springboot.service.ProjectMemberService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/project-member")

public class ProjectMemberController {
    @Autowired
    private ProjectMemberService projectMemberService;

    @GetMapping("/users/{id}/projects/ids")
    public ResponseEntity<List<String>> getProjectIdsByUserId(
        @PathVariable String id, 
        @RequestParam(defaultValue = "0") Integer page, 
        @RequestParam(defaultValue = "5") Integer size,
        @RequestParam(defaultValue = "true") boolean enablePagination) {

        return ResponseEntity
            .ok(projectMemberService.getProjectIdsByUserId(id, page, size, enablePagination));
    }

    @GetMapping("/projects/{id}/members")
    public ResponseEntity<List<ProjectMemberDTO>> getUsersByProjectId(@PathVariable String id) {
        return ResponseEntity.ok(projectMemberService.getUsersByProjectId(id));
    }

    @PostMapping
    public ResponseEntity<ProjectMemberResponseDTO> saveProjectMember(
        @Valid @RequestBody NewProjectMemberList membersList) {
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(projectMemberService.saveProjectMember(membersList.getMembers()));
    }

    @PutMapping("/projects/{projectId}/members/{userId}/update-role")
    public ResponseEntity<ProjectMemberResponseDTO> updateMemberRole(@PathVariable String projectId, 
        @PathVariable String userId, @RequestParam Integer role) {

        return ResponseEntity.ok(projectMemberService.updateMemberRole(projectId, userId, role));
    }

    @DeleteMapping("/projects/delete/{projectId}/members/{userId}")
    public ResponseEntity<ProjectMemberResponseDTO> deleteMember(
        @PathVariable String projectId, @PathVariable String userId) {
        
        return ResponseEntity.ok(projectMemberService.deleteMember(projectId, userId));
    }

    @DeleteMapping("/projects/delete/{id}")
    public ResponseEntity<ProjectMemberResponseDTO> deleteProject(@PathVariable String id) {
        return ResponseEntity.ok(projectMemberService.deleteProject(id));
    }
}
