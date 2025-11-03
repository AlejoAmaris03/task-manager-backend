package com.springboot.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.springboot.dto.NewUserAuthenticatedDTO;
import com.springboot.dto.ProjectMemberInfoDTO;
import com.springboot.dto.UserAuthInfo;
import com.springboot.dto.UserProfileInfoDTO;
import com.springboot.dto.UserResponseDTO;
import com.springboot.feignClient.AuthInterface;
import com.springboot.feignClient.ProjectMemberInterface;
import com.springboot.handler.ValidationException;
import com.springboot.model.User;
import com.springboot.repository.UserRepository;

@Service

public class UserService {
    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AuthInterface authInterface;
    
    @Autowired
    private ProjectMemberInterface projectMemberInterface;

    @Autowired
    private JwtService jwtService;

    private String EMAIL_ALREADY_EXISTS_MESSAGE = "Email already exists. Try another one.";
    private String USER_NOT_FOUND_MESSAGE = "User not found.";

    private User getUser(NewUserAuthenticatedDTO user) {
        return new User(
            user.getId(), 
            user.getName(), 
            user.getSurname(), 
            user.getEmail()
        );
    }

    private NewUserAuthenticatedDTO getNewUserAuthenticatedDTO(User user, String id) {
        return new NewUserAuthenticatedDTO(
            id, 
            user.getName(),
            user.getSurname(), 
            user.getEmail()
        );   
    }

    public List<User> getUsers() {
        return userRepo.findAll();
    }

    public User getUserById(String id) {
        return userRepo
            .findById(id)
            .orElseThrow(() -> new ValidationException(USER_NOT_FOUND_MESSAGE, HttpStatus.NOT_FOUND));
    }

    @SuppressWarnings("null")
    public List<User> getUsersToShareProject(String query, String projectId) {
        String queryLowerCase = query.toLowerCase();
        List<User> usersFiltered = new ArrayList<>();

        // Get all users with role 2 (user)
        List<String> usersIds = authInterface.getUsersIdsByRoleId(2).getBody();
        
        // Get project members ids
        List<ProjectMemberInfoDTO> members = projectMemberInterface.getUsersByProjectId(projectId).getBody();
        List<String> membersIds = members.stream().map(ProjectMemberInfoDTO::getId).collect(Collectors.toList());

        // Filter users by name, surname or email
        for(String userId : usersIds) {
            User user = getUserById(userId);
            
            if(user.getName().toLowerCase().contains(queryLowerCase) || user.getSurname().toLowerCase().contains(queryLowerCase) || 
                user.getEmail().toLowerCase().contains(queryLowerCase)) { 
                
                usersFiltered.add(user); 
            }
        }

        // Return users that are not in the project
        return usersFiltered
            .stream()
            .filter(u -> !membersIds.contains(u.getId()))
            .collect(Collectors.toList());
    }

    public UserResponseDTO saveUserAuthenticated(NewUserAuthenticatedDTO user) {
        userRepo
            .findUserByEmail(user.getEmail())
            .ifPresent(_ -> {
                throw new ValidationException(EMAIL_ALREADY_EXISTS_MESSAGE, HttpStatus.BAD_REQUEST);
            });

        userRepo.save(getUser(user));

        return UserResponseDTO
            .builder()
            .message("User saved successfully.")
            .build();
    }

    public UserResponseDTO updateUserProfileInfo(UserProfileInfoDTO profileInfo, String id) {
        User user = getUserById(id);

        user.setName(profileInfo.getName());
        user.setSurname(profileInfo.getSurname());
        userRepo.save(user);

        NewUserAuthenticatedDTO tokenData = getNewUserAuthenticatedDTO(user, id);
        String tokenUpdated = jwtService.updateToken(profileInfo.getToken(), tokenData);
            
        return UserResponseDTO
            .builder()
            .message("Personal details updated successfully.")
            .tokenUpdated(tokenUpdated)
            .build();
    }

    public UserResponseDTO updateUserAuthInfo(UserAuthInfo authInfo, String id) {
        User user = getUserById(id);

        userRepo
            .findUserByEmailExcludingOne(authInfo.getEmail(), id)
            .ifPresent(_ -> {
                throw new ValidationException(EMAIL_ALREADY_EXISTS_MESSAGE, HttpStatus.BAD_REQUEST);
            });

        // Update authentication info.
        Object _ = authInterface.updateAuthInfo(authInfo, id);
        
        user.setEmail(authInfo.getEmail());
        userRepo.save(user);
        
        NewUserAuthenticatedDTO tokenData = getNewUserAuthenticatedDTO(user, id);
        String tokenUpdated = jwtService.updateToken(authInfo.getToken(), tokenData);
            
        return UserResponseDTO
            .builder()
            .message("Authentication info. updated successfully.")
            .tokenUpdated(tokenUpdated)
            .build();
    }
}

