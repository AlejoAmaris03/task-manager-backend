package com.springboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.springboot.model.UserAuth;
import com.springboot.model.UserPrincipal;
import com.springboot.repository.AuthenticationRepository;

@Service

public class MyUserDetailsService implements UserDetailsService {
    @Autowired
    private AuthenticationRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuth user = repository
            .findUserByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        return new UserPrincipal(user);
    }
}
