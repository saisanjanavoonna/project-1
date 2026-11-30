package com.deloitte.its.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Entry point. @SpringBootApplication scans THIS package and all sub-packages
 * (model, service, controller ...) for Spring components.
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

    /**
     * A "bean" is an object Spring creates once and hands to any class that asks for it.
     * UserService asks for a PasswordEncoder, and this method is where Spring gets it.
     * BCrypt turns "Passw0rd!" into an irreversible hash like "$2a$10$...".
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
