package com.springboot.security;

import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import com.springboot.dto.NewUserDTO;
import com.springboot.dto.UserDTO;
import com.springboot.dto.UserTokenDTO;
import com.springboot.feignConfig.NotificationInterface;
import com.springboot.feignConfig.UserInterface;
import com.springboot.model.UserAuth;
import com.springboot.repository.AuthenticationRepository;
import com.springboot.service.JwtService;
import com.springboot.utils.RoleEnum;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j

public class MyOAuth2SuccessHandler implements AuthenticationSuccessHandler {
    @Autowired
    private AuthenticationRepository repository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserInterface userInterface;
    
    @Autowired
    private NotificationInterface notificationInterface;

    @Autowired
    private ApplicationContext applicationContext;

    private UserAuth saveUser(String email, OAuth2User user, String password) {        
        String id = UUID.randomUUID().toString();

        Object _ = userInterface.saveUserAuthenticated(new UserDTO(
            id, 
            user.getAttribute("given_name"), 
            user.getAttribute("family_name"),   
            email
        ));
            
        return repository.save(new UserAuth(
            id,
            email, 
            applicationContext.getBean(BCryptPasswordEncoder.class).encode(password), 
            2 // Role user (2)
        ));
    }

    private NewUserDTO getNewUserDTO(UserAuth user, OAuth2User oAuth2User, String password) {
        return new NewUserDTO(
            oAuth2User.getAttribute("given_name"), 
            oAuth2User.getAttribute("family_name"),
            user.getEmail(), 
            password
        );
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        OAuth2User user = (OAuth2User) authentication.getPrincipal();
        String email = user.getAttribute("email");
        String password = UUID.randomUUID().toString().substring(0, 10);
        
        UserAuth userRetrieved = repository
            .findUserByEmail(email)
            .orElseGet(() -> saveUser(email, user, password));

        String token = jwtService.generateToken(new UserTokenDTO(
            userRetrieved.getId(), 
            user.getAttribute("given_name"),
            user.getAttribute("family_name"),
            email,
            RoleEnum.ROLE_USER)
        );

        // Send welcome email
        notificationInterface.sendWelcomeMessageOAuth2(getNewUserDTO(userRetrieved, user, password));
        
        response.sendRedirect("http://localhost:4200/oauth2?token=" + token);
    }
}
