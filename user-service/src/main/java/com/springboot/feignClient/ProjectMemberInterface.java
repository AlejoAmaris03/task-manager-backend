package com.springboot.feignClient;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.springboot.dto.ProjectMemberInfoDTO;

@FeignClient("PROJECT-MEMBER-SERVICE")

public interface ProjectMemberInterface {
    @GetMapping("/project-member/projects/{id}/members")
    public ResponseEntity<List<ProjectMemberInfoDTO>> getUsersByProjectId(@PathVariable String id);
}
