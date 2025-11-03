package com.springboot.feignClient;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.springboot.dto.NewProjectMemberList;
import com.springboot.dto.ProjectMemberInfoDTO;
import jakarta.validation.Valid;

@FeignClient("PROJECT-MEMBER-SERVICE")

public interface ProjectMemberInterface {
   @GetMapping("/project-member/users/{id}/projects/ids")
    public ResponseEntity<List<String>> getProjectIdsByUserId(
        @PathVariable String id, 
        @RequestParam(defaultValue = "0") Integer page, 
        @RequestParam(defaultValue = "5") Integer size,
        @RequestParam(defaultValue = "true") boolean enablePagination);

    @GetMapping("/project-member/projects/{id}/members")
    public ResponseEntity<List<ProjectMemberInfoDTO>> getUsersByProjectId(@PathVariable String id);

    @PostMapping("/project-member")
    public ResponseEntity<?> saveProjectMember(@Valid @RequestBody NewProjectMemberList membersList);

    @PutMapping("/project-member/projects/{projectId}/members/{userId}/update-role")
    public ResponseEntity<?> updateMemberRole(@PathVariable String projectId, @PathVariable String userId, 
        @RequestParam Integer role);

    @DeleteMapping("/project-member/projects/delete/{projectId}/members/{userId}")
    public ResponseEntity<?> deleteMember(@PathVariable String projectId, @PathVariable String userId);

    @DeleteMapping("/project-member/projects/delete/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable String id);
}
