package com.training.day24.boot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * Demonstrates Spring Boot auto-configuration, starters, YAML configuration, and profiles.
 */
@SpringBootApplication
public class EventPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventPlatformApplication.class, args);
    }

    @Bean
    CommandLineRunner profileInfoRunner(
            Environment env,
            @Value("${app.name:Event Platform}") String appName,
            @Value("${app.environment-label:default}") String envLabel) {
        return args -> {
            System.out.println("=== Spring Boot Fundamentals ===");
            System.out.println("Application: " + appName);
            System.out.println("Environment Label: " + envLabel);
            System.out.println("Active Profiles: " + String.join(", ", env.getActiveProfiles()));
        };
    }
}
