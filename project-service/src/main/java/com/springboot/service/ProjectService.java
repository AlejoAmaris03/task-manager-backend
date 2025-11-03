package com.springboot.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.springboot.dto.NewLogDTO;
import com.springboot.dto.NewProjectDTO;
import com.springboot.dto.NewProjectMemberList;
import com.springboot.dto.ProjectMemberDTO;
import com.springboot.dto.ProjectMemberInfoDTO;
import com.springboot.dto.ProjectResponseDTO;
import com.springboot.dto.ProjectReviewDTO;
import com.springboot.dto.ProjectStatisticsDTO;
import com.springboot.dto.UserDTO;
import com.springboot.feignClient.CommentInterface;
import com.springboot.feignClient.LogInterface;
import com.springboot.feignClient.ProjectMemberInterface;
import com.springboot.feignClient.TaskInterface;
import com.springboot.feignClient.UserInterface;
import com.springboot.handler.ValidationException;
import com.springboot.model.Project;
import com.springboot.repository.ProjectRepository;
import com.springboot.wrapper.ProjectDetailsWrapper;

@Service

public class ProjectService {
    @Autowired
    private ProjectRepository projectRepo;

    @Autowired 
    private ProjectMemberInterface projectMemberInterface;

    @Autowired
    private TaskInterface taskInterface;

    @Autowired
    private UserInterface userInterface; 

    @Autowired
    private LogInterface logInterface;
    
    @Autowired
    private CommentInterface commentInterface;

    private String PROJECT_NAME_ALREADY_EXISTS_MESSAGGE = "Project name already exits. Try another one.";

    private Project getProjectById(String id) {
        return projectRepo
            .findById(id)
            .orElseThrow(() -> new ValidationException("Project not found.", HttpStatus.BAD_REQUEST));
    }

    private ProjectMemberDTO getProjectMemberDTO(NewProjectDTO project, String id, Integer role, LocalDateTime createdAt) {
        return new ProjectMemberDTO(
            id, 
            project.getUserId(), 
            role,
            createdAt
        );
    }

    private Project getProjectEntity(NewProjectDTO project, String id) {
        return new Project(
            id, 
            project.getName(),
            project.getDescription() == null ? null : project.getDescription(), 
            project.getStartDate() == null ? null : project.getStartDate(), 
            project.getEndDate() == null ? null : project.getEndDate(),
            LocalDateTime.now()
        );
    }

    private ProjectReviewDTO getProjectReviewWrapper(Project project, List<String> ownersNames, Integer members) {
        return new ProjectReviewDTO(
            project.getId(),
            project.getName(),
            project.getStartDate(), 
            project.getEndDate(), 
            ownersNames, 
            members,
            project.getCreatedAt()
        );
    }

    private List<ProjectMemberInfoDTO> getProjectOwners(List<ProjectMemberInfoDTO> members, String projectName) {
        // Get owner info.
        List<ProjectMemberInfoDTO> owners = members
            .stream()
            .filter(u -> u.getRole().equals("OWNER"))
            .collect(Collectors.toList());

        if(owners.isEmpty())
            throw new ValidationException("Project '" + projectName + "' have no owners.", HttpStatus.BAD_REQUEST);

        return owners;
    }
    
    private List<ProjectMemberInfoDTO> getProjectGuests(List<ProjectMemberInfoDTO> members) {
        // Get members info.
        return members
            .stream()
            .filter(u -> u.getRole().equals("GUEST"))
            .collect(Collectors.toList());
    }

    private void validateDates(LocalDate starDate, LocalDate endDate) {
        if(starDate != null && endDate != null && starDate.isAfter(endDate))
            throw new ValidationException("Start date must be less than End date", HttpStatus.BAD_REQUEST);
    }

    private void validatePermission(Project project, String userId, Boolean isOwner) {
        // Get project members
        List<ProjectMemberInfoDTO> members = projectMemberInterface
            .getUsersByProjectId(project.getId())
            .getBody();

        List<String> ids = null;

        if(isOwner) {
            List<ProjectMemberInfoDTO> owners = getProjectOwners(members, project.getName());
            ids = owners.stream().map(ProjectMemberInfoDTO::getId).collect(Collectors.toList());
        }
        else {
            List<ProjectMemberInfoDTO> membersList = getProjectGuests(members);
            ids = membersList.stream().map(ProjectMemberInfoDTO::getId).collect(Collectors.toList());
        }

        if(!ids.contains(userId))
            throw new ValidationException("You cannot perform this action.", HttpStatus.FORBIDDEN);
    }

    public ProjectDetailsWrapper getProjectDetails(String id) {
        Project project = getProjectById(id);
        
        // Get project members
        List<ProjectMemberInfoDTO> users = projectMemberInterface.getUsersByProjectId(id).getBody();

        // Get owners ids.
        List<ProjectMemberInfoDTO> owners = getProjectOwners(users, project.getName());
        List<String> ownersIds = owners.stream().map(ProjectMemberInfoDTO::getId).collect(Collectors.toList());

        return new ProjectDetailsWrapper(project, ownersIds);
    }

    @SuppressWarnings("null")
    public List<ProjectReviewDTO> getProjectsNamesByUserId(String id) {
        // Ensure user exists
        Object _ = userInterface.getUserById(id);

        // Get projects ids where user belongs to
        List<String> projectsIds = projectMemberInterface
            .getProjectIdsByUserId(id, 0, 3, true)
            .getBody();

        return projectsIds
            .stream()
            .map(projectId -> {
                Project project = getProjectById(projectId);
                return getProjectReviewWrapper(project, null, null);
            })
            .collect(Collectors.toList());
    }

    @SuppressWarnings("null")
    public List<ProjectReviewDTO> getProjectReviewByUserId(String id, Boolean enablePagination) {
        // Ensure user exists
        Object _ = userInterface.getUserById(id);

        // Get projects ids where user belongs to
        List<String> projectsIds = projectMemberInterface
            .getProjectIdsByUserId(id, 0, 5, enablePagination)
            .getBody();

        return projectsIds
            .stream()
            .map(projectId -> {
                // Get project info.
                Project project = getProjectById(projectId);

                // Get all project members
                List<ProjectMemberInfoDTO> users = projectMemberInterface.getUsersByProjectId(projectId).getBody();

                // Get owners info.
                List<ProjectMemberInfoDTO> owners = getProjectOwners(users, project.getName());
                List<String> ownersNames = owners.stream().map(ProjectMemberInfoDTO::getFullName).collect(Collectors.toList());
                
                return getProjectReviewWrapper(project, ownersNames, users.size());
            })
            .collect(Collectors.toList());
    }

    @SuppressWarnings("null")
    public ProjectStatisticsDTO getStatistics(String id) {
        Integer members = projectMemberInterface.getUsersByProjectId(id).getBody().size();
        ProjectStatisticsDTO statisticsDTO = taskInterface.getStatistics(id).getBody();

        return new ProjectStatisticsDTO(
            id, statisticsDTO.getTotalTasks(), statisticsDTO.getTasksToDo(),
            statisticsDTO.getTasksInProgress(), statisticsDTO.getTasksCompleted(),
            statisticsDTO.getPriorityLow(), statisticsDTO.getPriorityMedium(),
            statisticsDTO.getPriorityHigh(), members);
    }

    @SuppressWarnings("null")
    public List<ProjectMemberInfoDTO> getProjectMembers(String id, String orderBy, Boolean isAscendig) {
        // Get the members
        List<ProjectMemberInfoDTO> members = projectMemberInterface
            .getUsersByProjectId(id)
            .getBody();

        // Sorted the list by name or role
        Comparator<ProjectMemberInfoDTO> comparator = orderBy.equals("name")
            ? Comparator.comparing(ProjectMemberInfoDTO::getFullName)
            : Comparator.comparing(ProjectMemberInfoDTO::getRole);

        // Sorted the list ascending or descending
        comparator = isAscendig 
            ? comparator
            : comparator.reversed();
        
        return members
            .stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    @SuppressWarnings("null")
    public ProjectResponseDTO saveProject(NewProjectDTO project) {
        projectRepo
            .findByName(project.getName())
            .ifPresent(_ -> {
                throw new ValidationException(PROJECT_NAME_ALREADY_EXISTS_MESSAGGE, HttpStatus.BAD_REQUEST);
            });

        validateDates(project.getStartDate(), project.getEndDate());

        // Ensure user exists
        UserDTO user = userInterface.getUserById(project.getUserId()).getBody();

        String id = UUID.randomUUID().toString();
        List<ProjectMemberDTO> member = List.of(getProjectMemberDTO(project, id, 1, LocalDateTime.now()));

        // Save owner as member of the project
        Object _ = projectMemberInterface.saveProjectMember(new NewProjectMemberList(member));

        // Save project
        projectRepo.save(getProjectEntity(project, id));

        // Save log
        String userFullName = user.getName() + " " + user.getSurname();
        ProjectMemberInfoDTO userLog = new ProjectMemberInfoDTO(project.getUserId(), userFullName, null, null);
        String action = "Project named '" + project.getName() + "' created.";
        Object _ = logInterface.saveLog(new NewLogDTO(id,  userLog, action));

        return new ProjectResponseDTO("Project created successfully.");
    }

    public ProjectResponseDTO updateProject(String id, NewProjectDTO project) {
        // Fetch the project
        Project projectRetrieved = getProjectById(id);

        validatePermission(projectRetrieved, project.getUserId(), true);

        // Check the name
        projectRepo
            .findByNameExcludingOneById(id, project.getName())
            .ifPresent(_ -> {
                throw new ValidationException(PROJECT_NAME_ALREADY_EXISTS_MESSAGGE, HttpStatus.BAD_REQUEST);
            });

        validateDates(project.getStartDate(), project.getEndDate());

        // Update fields
        projectRetrieved.setName(project.getName());
        projectRetrieved.setDescription(project.getDescription());
        projectRetrieved.setStartDate(project.getStartDate());
        projectRetrieved.setEndDate(project.getEndDate());

        projectRepo.save(projectRetrieved);

        return new ProjectResponseDTO("Project updated successfully.");
    }

    @SuppressWarnings("null")
    public ProjectResponseDTO leaveProject(String projectId, String userId) {
        Project project = getProjectById(projectId);

        // Get project members
        List<ProjectMemberInfoDTO> members = projectMemberInterface.getUsersByProjectId(projectId).getBody();

        // Check if user is owner
        List<ProjectMemberInfoDTO> owners = getProjectOwners(members, project.getName());
        Boolean isOwner = owners
            .stream()
            .map(ProjectMemberInfoDTO::getId)
            .collect(Collectors.toList())
            .contains(userId);

        if(isOwner) { // If user is owner
            if(members.size() > 1) { // If there are more members
                if(owners.size() == 1) { // If there's just 1 owner
                    ProjectMemberInfoDTO newOwner = getProjectGuests(members).get(0); // Get one random member (no owner)

                    Object _ = projectMemberInterface.updateMemberRole(projectId, newOwner.getId(), 1); // Change project owner
                    Object _ = projectMemberInterface.deleteMember(projectId, userId); // Delete current owner from the project
                }
                else { // If there's more than 1 owner
                    Object _ = projectMemberInterface.deleteMember(projectId, userId); // Delete owner from the project
                }
            }
            else { // If there are no more members
                // Delete tasks, comments and logs
                Object _ = taskInterface.deleteTasksByProjectId(projectId);
                Object _ = logInterface.deleteLogsByProjectId(projectId);
                Object _ = commentInterface.deleteCommentsByProjectId(projectId);

                Object _ = projectMemberInterface.deleteProject(projectId); // Delete the member
                projectRepo.deleteById(projectId); // Delete the project
            }
        }
        else { // If don't
            Object _ = projectMemberInterface.deleteMember(projectId, userId); // Delete member from the project
        }

        return new ProjectResponseDTO("You left the project successfully.");
    }

    public ProjectResponseDTO deleteProject(String projectId, String userId) {
        Project project = getProjectById(projectId);
        
        validatePermission(project, userId, true);

        // Delete tasks, comments and logs
        Object _ = taskInterface.deleteTasksByProjectId(projectId);
        Object _ = logInterface.deleteLogsByProjectId(projectId);
        Object _ = commentInterface.deleteCommentsByProjectId(projectId);

        Object _ = projectMemberInterface.deleteProject(projectId); // Delete all the members
        projectRepo.deleteById(projectId); // Delete the project

        return new ProjectResponseDTO("Project deleted successfully.");
    }
}
