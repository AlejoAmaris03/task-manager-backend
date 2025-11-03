package com.springboot.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import com.springboot.service.JwtService;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j

public class TokenChannelInterceptor implements ChannelInterceptor {
    @Autowired
    private JwtService jwtService;

    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if(StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Extract token from STOMP header
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if(authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if(jwtService.isTokenValid(token)) {
                    UserDetails username = jwtService.extractUserDetailsFromToken(token);

                    UsernamePasswordAuthenticationToken auth = 
                        new UsernamePasswordAuthenticationToken(username, null, username.getAuthorities());
                    
                        accessor.setUser(auth); // attach auth to WebSocket session
                } 
                else {
                    log.error("Invalid JWT token");
                    throw new IllegalArgumentException("Invalid JWT token");
                }
            } 
            else {
                log.error("Missing Authorization header");
                throw new IllegalArgumentException("Missing Authorization header");
            }
        }

        return message;
    }
}
