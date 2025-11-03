package com.springboot.feignClient;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.springboot.dto.UserAuthInfo;
import jakarta.validation.Valid;

@FeignClient("AUTH-SERVICE")

public interface AuthInterface {
    @PutMapping("/auth/update/{id}")
    public ResponseEntity<?> updateAuthInfo(@Valid @RequestBody UserAuthInfo authInfo, @PathVariable String id);

    @GetMapping("/auth/users/role/{roleId}")
    public ResponseEntity<List<String>> getUsersIdsByRoleId(@PathVariable Integer roleId);
}
