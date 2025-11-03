package com.springboot.feignConfig;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.springboot.dto.UserDTO;
import jakarta.validation.Valid;

@FeignClient("USER-SERVICE")

public interface UserInterface {
    @GetMapping("/user/by-id/{id}")
    public ResponseEntity<UserDTO> getUserById(@Valid @PathVariable String id);

    @PostMapping("/user/save-authenticated")
    public ResponseEntity<?> saveUserAuthenticated(@Valid @RequestBody UserDTO user);
}
