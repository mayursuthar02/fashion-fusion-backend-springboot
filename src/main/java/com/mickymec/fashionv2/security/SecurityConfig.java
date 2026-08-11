package com.mickymec.fashionv2.security;

import com.mickymec.fashionv2.security.ratelimit.RateLimitFilter;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RateLimitFilter rateLimitFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/users/signup",
                                "/api/users/login",
                                "/api/users/logout",
                                "/api/users/refresh"
                        ).permitAll()

                        .requestMatchers(
                                "/api/products/get-product-details/**",
                                "/api/products/get-product/**",
                                "/api/products/get-all-product",
                                "/api/products/v2/get-all-product",
                                "/api/products/filter-properties",
                                "/api/products/get-filter-product",
                                "/api/products/v1/search/**",
                                "/api/products/v2/search"
                        ).permitAll()

                        .requestMatchers(
                                "/api/reviews/by-product/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/payments/webhook"
                        ).permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        rateLimitFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .addFilterAfter(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }
}