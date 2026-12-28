package com.bank.notification.config;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            InternalNotificationAuthFilter internalFilter)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR)
                    .permitAll()

                // Only trusted internal services
                .requestMatchers("/internal/notifications/events")
                    .hasRole("INTERNAL")

                // Customer notification APIs require JWT
                .requestMatchers(
                        "/api/notifications",
                        "/api/notifications/**")
                    .authenticated()

                .anyRequest().authenticated()
            )

            // Validate customer JWT
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> {})
            )

            .httpBasic(basic -> basic.disable())

            .formLogin(form -> form.disable())

            // Register internal authentication filter
            .addFilterBefore(
                    internalFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Prevent duplicate servlet filter registration
    @Bean
    public FilterRegistrationBean<InternalNotificationAuthFilter>
            internalFilterRegistration(
                    InternalNotificationAuthFilter filter) {

        FilterRegistrationBean<InternalNotificationAuthFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}