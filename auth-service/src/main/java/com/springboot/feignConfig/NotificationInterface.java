package com.springboot.feignConfig;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.springboot.dto.NewUserDTO;
import com.springboot.dto.UserDTO;
import jakarta.validation.Valid;

@FeignClient("NOTIFICATION-SERVICE")

public interface NotificationInterface {
    @PostMapping("/notification/welcome-message/oauth2-login")
    public ResponseEntity<?> sendWelcomeMessageOAuth2(@Valid @RequestBody NewUserDTO user);

    @PostMapping("notification//welcome-message/basic-login")
    public ResponseEntity<?> sendWelcomeMessageBasicLoging(@Valid @RequestBody UserDTO user);
}
