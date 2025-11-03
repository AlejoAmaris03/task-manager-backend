package com.springboot.service;

import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.springboot.dto.NewUserAuthenticatedDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service

public class JwtService {
    @Value("${jwt.key}")
    private String key;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }

    public String updateToken(String token, NewUserAuthenticatedDTO user) {
        Claims claims = Jwts
            .parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

        return Jwts
            .builder()
            .issuedAt(claims.getIssuedAt())
            .expiration(claims.getExpiration())
            .signWith(getKey())
            .claim("id", user.getId())
            .claim("name", user.getName())
            .claim("surname", user.getSurname())
            .claim("email", user.getEmail())
            .claim("role", claims.get("role"))
            .compact();
    }
}
