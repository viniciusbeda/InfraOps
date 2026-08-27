package com.infraops.backend.config;

import com.infraops.backend.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // Login público
                        .requestMatchers("/api/auth/**").permitAll()
                        
                        // Página de erro do Spring
                        .requestMatchers("/error").permitAll()

                        // Consulta de ativos
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/assets/**")
                        .hasAnyRole("ADMIN", "TECHNICIAN", "USER")

                        // Criação de ativos
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/assets/**")
                        .hasRole("ADMIN")

                        // Alteração de ativos
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/assets/**")
                        .hasRole("ADMIN")

                        // Exclusão de ativos
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/assets/**")
                        .hasRole("ADMIN")

                        // Qualquer outro endpoint precisa estar autenticado
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}