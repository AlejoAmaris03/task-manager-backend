package com.springboot.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.AuthResponseDTO;
import com.springboot.dto.NewUserDTO;
import com.springboot.dto.UserAuthDTO;
import com.springboot.model.AuthInfo;
import com.springboot.service.AuthenticationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")

public class AuthenticationController {
    @Autowired
    private AuthenticationService authService;

    @GetMapping("/users/role/{roleId}")
    public ResponseEntity<List<String>> getUsersIdsByRoleId(@PathVariable Integer roleId) {
        return ResponseEntity.ok(authService.getUsersIdsByQueryAndRole(roleId));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> authenticateUser(@Valid @RequestBody UserAuthDTO user) {
        return ResponseEntity.ok(authService.authenticateUser(user));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registerUser(@Valid @RequestBody NewUserDTO user) {
        return ResponseEntity.ok(authService.registerUser(user));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<AuthResponseDTO> updateAuthInfo(@Valid @RequestBody AuthInfo authInfo, 
        @PathVariable String id) {

        return ResponseEntity.ok(authService.updateAuthInfo(authInfo, id));
    }
}
