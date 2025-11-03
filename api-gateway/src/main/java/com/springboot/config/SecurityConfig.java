package com.springboot.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity

public class SecurityConfig {
    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(c -> c.disable())
            .authorizeExchange((request -> request
                // Public paths
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .pathMatchers("/auth-service/auth/login", "/auth-service/auth/register").permitAll()
                .pathMatchers("/comment-service/ws/**", "/logs-service/ws/**").permitAll()
                
                // User/Admin has access
                .pathMatchers("/user-service/user/update/profile-info/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers("/user-service/user/update/auth-info/**").hasAnyRole("USER", "ADMIN")
                
                // Admin access
                .pathMatchers("/user-service/user**").hasRole("ADMIN")
                
                // User access
                .pathMatchers("/auth-service/auth/users/**").hasAnyRole("USER")
                .pathMatchers("/project-service/project/**").hasAnyRole("USER")
                .pathMatchers("/project-member-service/project-member/**").hasAnyRole("USER")
                .pathMatchers("/task-service/task/**").hasAnyRole("USER")
                .pathMatchers("/comment-service/comment/**").hasAnyRole("USER")
                .pathMatchers("/logs-service/log/**").hasAnyRole("USER")
                
                // Any other path needs authentication
                .anyExchange().authenticated()
            ))
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
            .addFilterBefore(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
            .build();
    }
}
