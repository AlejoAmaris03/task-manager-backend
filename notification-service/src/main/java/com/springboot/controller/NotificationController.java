package com.springboot.controller;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.springboot.dto.NotificationResponseDTO;
import com.springboot.dto.UserBasicDTO;
import com.springboot.dto.UserOAuth2DTO;
import com.springboot.service.NotificationService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/notification")

public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @PostMapping("/welcome-message/oauth2-login")
    public ResponseEntity<NotificationResponseDTO> sendWelcomeMessageOAuth2(
        @Valid @RequestBody UserOAuth2DTO user) throws MessagingException, IOException, InterruptedException, ExecutionException {
        
        return ResponseEntity.ok(notificationService.sendWelcomeMessageOAuth2(user).get());
    }
    
    @PostMapping("/welcome-message/basic-login")
    public ResponseEntity<NotificationResponseDTO> sendWelcomeMessageBasicLoging(
        @Valid @RequestBody UserBasicDTO user) throws MessagingException, IOException, InterruptedException, ExecutionException {
        
        return ResponseEntity.ok(notificationService.sendWelcomeMessageBasicLoging(user).get());
    }
}
