package com.springboot.config;

import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.springboot.dto.UserDTO;
import com.springboot.feignConfig.UserInterface;
import com.springboot.model.UserAuth;
import com.springboot.repository.AuthenticationRepository;

@Configuration

public class DataInitializer {
    @SuppressWarnings("unused")
    @Bean
    public CommandLineRunner initUser(AuthenticationRepository repo, UserInterface userInterface) {
        return user -> {
            // Admin account
            if(repo.findUserByEmail("admin@admin.com") == null) {
                String id = UUID.randomUUID().toString();

                // Adding user in user-auth table
                repo.save(new UserAuth(
                    id, //Random ID
                    "admin@admin.com", // Email
                    new BCryptPasswordEncoder(12).encode("admin"),  // Password encrypted
                    1 // Role ID
                ));

                // Adding user in users table
                userInterface.saveUserAuthenticated(new UserDTO(
                    id, 
                    "Admin name", 
                    "Admin surname", 
                    "admin@admin.com")
                );
            }
        };
    }
}
