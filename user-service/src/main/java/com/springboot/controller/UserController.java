package com.springboot.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.NewUserAuthenticatedDTO;
import com.springboot.dto.UserAuthInfo;
import com.springboot.dto.UserProfileInfoDTO;
import com.springboot.dto.UserResponseDTO;
import com.springboot.model.User;
import com.springboot.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/user")

public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }
    
    @GetMapping("/by-id/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/filter/to-share")
    public ResponseEntity<List<User>> getUsersToShareProject(
        @RequestParam String projectId, @RequestParam String query) {

        return ResponseEntity.ok(userService.getUsersToShareProject(query, projectId));
    }

    @PostMapping("/save-authenticated")
    public ResponseEntity<UserResponseDTO> saveUserAuthenticated(@Valid @RequestBody NewUserAuthenticatedDTO user) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(userService.saveUserAuthenticated(user));
    }

    @PutMapping("/update/profile-info/{id}")
    public ResponseEntity<UserResponseDTO> updateUserProfileInfo(@Valid @RequestBody UserProfileInfoDTO profileInfo,
        @PathVariable String id) {

        return ResponseEntity.ok(userService.updateUserProfileInfo(profileInfo, id));
    }

    @PutMapping("/update/auth-info/{id}")
    public ResponseEntity<UserResponseDTO> updateUserAuthInfo(@Valid @RequestBody UserAuthInfo authInfo,
        @PathVariable String id) {

        return ResponseEntity.ok(userService.updateUserAuthInfo(authInfo, id));
    }
}
