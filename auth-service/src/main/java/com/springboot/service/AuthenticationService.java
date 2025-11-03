package com.springboot.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.springboot.dto.AuthResponseDTO;
import com.springboot.dto.NewUserDTO;
import com.springboot.dto.UserAuthDTO;
import com.springboot.dto.UserDTO;
import com.springboot.dto.UserTokenDTO;
import com.springboot.feignConfig.NotificationInterface;
import com.springboot.feignConfig.UserInterface;
import com.springboot.handler.ValidationException;
import com.springboot.model.AuthInfo;
import com.springboot.model.UserAuth;
import com.springboot.model.UserPrincipal;
import com.springboot.repository.AuthenticationRepository;
import com.springboot.utils.RoleEnum;

@Service

public class AuthenticationService {
    @Autowired
    private AuthenticationRepository repository;

    @Autowired
    private UserInterface userInterface;
    
    @Autowired
    private NotificationInterface notificationInterface;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private UserTokenDTO getUserTokenDTO(UserDTO user, int role) {
        return new UserTokenDTO(
            user.getId(), 
            user.getName(), 
            user.getSurname(), 
            user.getEmail(),
            RoleEnum.values()[role]
        );
    }

    private UserDTO getUserDTO(NewUserDTO user, String id) {
        return new UserDTO(
            id, 
            user.getName(), 
            user.getSurname(), 
            user.getEmail()
        );
    }

    private UserAuth getUserAuth(NewUserDTO user, String id) {
        return new UserAuth(
            id,
            user.getEmail(), 
            passwordEncoder.encode(user.getPassword()), 
            2 // Role user (2)
        );
    }

    private Authentication getAuthentication(UserAuthDTO user) {
        try {
            return authManager
                .authenticate(new UsernamePasswordAuthenticationToken(
                    user.getEmail(), 
                    user.getPassword())
                );   
        } 
        catch(BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password.");
        }
    }

    public List<String> getUsersIdsByQueryAndRole(Integer roleId) {
        return repository.findAllByRole(roleId)
            .stream()
            .map(UserAuth::getId)
            .collect(Collectors.toList());
    }

    public AuthResponseDTO authenticateUser(UserAuthDTO user) {
        Authentication authentication = getAuthentication(user);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        UserAuth userAuth = userPrincipal.getUser();
        UserDTO userDTO = userInterface.getUserById(userAuth.getId()).getBody();
        UserTokenDTO userToken = getUserTokenDTO(userDTO, userAuth.getRole() - 1);

        return AuthResponseDTO
            .builder()
            .token(jwtService.generateToken(userToken))
            .build();
    }

    public AuthResponseDTO registerUser(NewUserDTO user) {
        repository
            .findUserByEmail(user.getEmail())
            .ifPresent(_ -> {
                throw new ValidationException("Email already exits. Try another one.", HttpStatus.BAD_REQUEST);
            });

        String id = UUID.randomUUID().toString();
        UserDTO userDTO = getUserDTO(user, id);

        // Save user personal info.
        Object _ = userInterface.saveUserAuthenticated(userDTO);
            
        repository.save(getUserAuth(user, id));

        // Send welcome email
        Object _ = notificationInterface.sendWelcomeMessageBasicLoging(userDTO);

        return AuthResponseDTO
            .builder()
            .message("User registered successfully.")
            .build();
    }

    public AuthResponseDTO updateAuthInfo(AuthInfo authInfo, String id) {
        UserAuth user = repository.findById(id)
            .orElseThrow(() -> new ValidationException("User not found", HttpStatus.NOT_FOUND));

        user.setEmail(authInfo.getEmail());

        if(authInfo.getPassword() != null && !authInfo.getPassword().isEmpty())
            user.setPassword(passwordEncoder.encode(authInfo.getPassword()));
            
        repository.save(user);

        return AuthResponseDTO
            .builder()
            .message("Info. updated successfully.")
            .build();
    }
}
