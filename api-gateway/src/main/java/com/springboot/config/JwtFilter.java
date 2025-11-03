package com.springboot.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import com.springboot.service.JwtService;
import reactor.core.publisher.Mono;

@Component

public class JwtFilter implements WebFilter {
    @Autowired
    private JwtService jwtService;

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String request = exchange.getRequest().getHeaders().getFirst("Authorization");
        String token = null;
        UserDetails userDetails = null;

        if(request != null && request.startsWith("Bearer ")) {
            token = request.substring(7);
            userDetails = jwtService.extractUserDetailsFromToken(token);
        }

        if(userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if(jwtService.isTokenValid(token)) {
                UsernamePasswordAuthenticationToken auth = 
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                SecurityContext context = new SecurityContextImpl(auth);
                // UserToken user = jwtService.extractUserInfoFromToken(token);
                // ServerHttpRequest httpRequest = exchange.getRequest().mutate()
                //     .header("id", user.getId())
                //     .header("name", user.getName())
                //     .header("surname", user.getSurname())
                //     .header("email", user.getEmail())
                //     .header("role", user.getRole())
                //     .build();

                // ServerWebExchange exchangeModified = exchange
                //     .mutate()
                //     .request(httpRequest)
                //     .build();

                return chain.filter(exchange).contextWrite(
                    ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context))
                );
            }
        }

        return chain.filter(exchange);
    }
}
