package com.springboot.service;

import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.springboot.dto.UserTokenDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service

public class JwtService {
    @Value("${JWT.KEY}")
    private String key;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }
    
    public String generateToken(UserTokenDTO user) {
        return Jwts
            .builder()
            .signWith(getKey())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + 1000 * 3600))
            .claim("id", user.getId())
            .claim("name", user.getName())
            .claim("surname", user.getSurname())
            .claim("email", user.getEmail())
            .claim("role", user.getRole())
            .compact();
    }
}
