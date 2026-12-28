package com.nova.banking.auth.security;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean // Registers the SecurityFilterChain as a Spring-managed bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
 
        http
            // Disable Cross-Site Request Forgery (CSRF) protection.
            // Commonly disabled for stateless REST APIs using token-based auth (e.g., JWT).
            .csrf(csrf -> csrf.disable())
            
            //REST API uses stateless JWT authentication.
            .sessionManagement(session ->
		            session.sessionCreationPolicy(
		                SessionCreationPolicy.STATELESS))
            // Configure URL-level authorization rules
            .authorizeHttpRequests(auth -> auth
                // Let the container's /error dispatch through so real statuses
                // (400/409/405...) are not masked as 403 for anonymous callers.
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                // Allow public (unauthenticated) access to registration and login endpoints
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/me",
                    // JWT is validated by the gateway and by AuthServiceImpl via the Bearer token
                    "/api/auth/logout-all",
                    "/api/auth/sessions"
                ).permitAll()
                .requestMatchers("/actuator/**").permitAll()
                // Require authentication for every other request in the application
                .anyRequest().authenticated()
            )
 
            // Disable default HTTP Basic authentication (browser popup login)
            .httpBasic(basic -> basic.disable())
 
            // Disable Spring Security's default HTML form-based login page
            .formLogin(form -> form.disable());
 
        // Build and return the configured security filter chain
        return http.build();
    }
}