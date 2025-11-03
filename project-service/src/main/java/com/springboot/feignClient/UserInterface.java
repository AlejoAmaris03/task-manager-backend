package com.springboot.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.springboot.dto.UserDTO;
import jakarta.validation.Valid;

@FeignClient("USER-SERVICE")

public interface UserInterface {
    @GetMapping("/user/by-id/{id}")
    public ResponseEntity<UserDTO> getUserById(@Valid @PathVariable String id);
}
