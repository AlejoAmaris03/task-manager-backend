package com.springboot.service;

import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import com.springboot.model.UserToken;
import com.springboot.model.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service

public class JwtService {
    @Value("${JWT.KEY}")
    private String key;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }

    private Claims extractClaims(String token) {
        return Jwts
            .parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean isTokenValid(String token) {
        return Jwts
            .parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getExpiration()
            .after(new Date(System.currentTimeMillis()));
    }

    public UserDetails extractUserDetailsFromToken(String token) {
        Claims claims = extractClaims(token);
        UserToken user = new UserToken(
            (String) claims.get("id"), 
            (String) claims.get("name"), 
            (String) claims.get("surname"), 
            (String) claims.get("email"), 
            (String) claims.get("role")
        );

        return new UserPrincipal(user);
    }

    public UserToken extractUserInfoFromToken(String token) {
        Claims claims = extractClaims(token);
        return new UserToken(
            (String) claims.get("id"), 
            (String) claims.get("name"), 
            (String) claims.get("surname"), 
            (String) claims.get("email"), 
            (String) claims.get("role")
        );
    }
}
