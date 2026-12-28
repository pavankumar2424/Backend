package com.nova.banking.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.nova.banking.auth.entity.User;
import com.nova.banking.auth.repository.UserRepository;


@Configuration
public class AdminInitializer {

	@Value("${app.admin.name}")

    private String adminName;
 
    @Value("${app.admin.email}")

    private String adminEmail;
 
    @Value("${app.admin.password}")

    private String adminPassword;
 
    @Bean
    public CommandLineRunner createAdmin(UserRepository repository,

            PasswordEncoder passwordEncoder) {
 
        return args -> {
 
            // Check whether administrator already exists.

            if (!repository.existsByEmailIgnoreCase(adminEmail)) {
 
                User admin = new User();
 
                admin.setName(adminName);

                admin.setEmail(adminEmail);
 
                // Hash the administrator password.

                admin.setPassword(passwordEncoder.encode(adminPassword));
 
                // Override the default ROLE_USER.

                admin.setRole("ROLE_ADMIN");
 
                // Save administrator in MySQL.

                repository.save(admin);
 
                System.out.println(

                    "Administrator account created successfully.");
 
            } else {
 
                System.out.println(

                    "Administrator account already exists.");

            }

        };

    }

 
}
