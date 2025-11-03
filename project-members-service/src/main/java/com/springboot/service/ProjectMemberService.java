package com.springboot.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.springboot.dto.NewProjectMembersDTO;
import com.springboot.dto.ProjectMemberDTO;
import com.springboot.dto.ProjectMemberResponseDTO;
import com.springboot.dto.UserDTO;
import com.springboot.feignClient.UserInterface;
import com.springboot.handler.ValidationException;
import com.springboot.model.ProjectMember;
import com.springboot.model.ProjectMemberId;
import com.springboot.repository.ProjectMemberRepository;
import com.springboot.utils.MemberRole;

@Service

public class ProjectMemberService {
    @Autowired
    private ProjectMemberRepository projectMemberRepo;

    @Autowired
    private UserInterface userInterface;

    private ProjectMemberId getProjectMemberId(String projectId, String userId) {
        return new ProjectMemberId(projectId, userId);
    }

    private ProjectMember getProjectMemberEntity(NewProjectMembersDTO member) {
        return new ProjectMember(
            getProjectMemberId(member.getProjectId(), member.getUserId()),
            member.getRole(),
            member.getCreatedAt()
        );
    }

    private ProjectMemberDTO getProjectMemberDTO(UserDTO user, Integer role) {
        return new ProjectMemberDTO(
            user.getId(),
            user.getName() + " " + user.getSurname(), 
            user.getEmail(),
            MemberRole.values()[role - 1].toString()
        );
    }

    public List<String> getProjectIdsByUserId(String id, Integer page, Integer size, Boolean enablePagination) {
        Pageable pageable = enablePagination 
            ? PageRequest.of(page, size) 
            : Pageable.unpaged();

        return projectMemberRepo
            .findByIdUserIdOrderByCreatedAtDesc(id, pageable)
            .getContent()
            .stream()
            .map(p -> p.getId().getProjectId())
            .collect(Collectors.toList());
    }

    public List<ProjectMemberDTO> getUsersByProjectId(String id) {
        List<ProjectMember> projects = projectMemberRepo
            .findByIdProjectId(id, Pageable.unpaged())
            .getContent();

        return projects
            .stream()
            .map(p -> {
                return getProjectMemberDTO(
                    userInterface.getUserById(p.getId().getUserId()).getBody(), 
                    p.getRole()
                );
            })
            .collect(Collectors.toList());
    }

    public ProjectMemberResponseDTO saveProjectMember(List<NewProjectMembersDTO> members) {
        if(members.isEmpty())
            throw new ValidationException("There must be at least 1 member.", HttpStatus.BAD_REQUEST);

        List<ProjectMember> membersList = members
            .stream()
            .map(this::getProjectMemberEntity)
            .collect(Collectors.toList());

        projectMemberRepo.saveAll(membersList);
        
        return new ProjectMemberResponseDTO("Project member(s) saved successfully.");
    }
    
    public ProjectMemberResponseDTO updateMemberRole(String projectId, String userId, Integer role) {
        if(role < 1 || role > 2)
            throw new ValidationException("Role not valid.", HttpStatus.BAD_REQUEST);

        // Get the project member
        ProjectMember member = projectMemberRepo
            .findById(getProjectMemberId(projectId, userId))
            .orElseThrow(() -> new ValidationException("Project member not found.", HttpStatus.BAD_REQUEST));

        member.setRole(role);
        projectMemberRepo.save(member);

        return new ProjectMemberResponseDTO("Member role updated successfully.");
    }
    
    public ProjectMemberResponseDTO deleteMember(String projectId, String userId) {
        projectMemberRepo.deleteById(getProjectMemberId(projectId, userId));
        return new ProjectMemberResponseDTO("Member deleted successfully.");
    }

    @Transactional
    public ProjectMemberResponseDTO deleteProject(String id) {
        projectMemberRepo.deleteByProjectId(id);
        return new ProjectMemberResponseDTO("Project deleted successfully.");
    }
}
