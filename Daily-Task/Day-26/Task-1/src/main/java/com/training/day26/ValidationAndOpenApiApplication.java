package com.training.day26;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Event Ticketing API",
                version = "1.0.0",
                description = "Day 26 demo: Bean Validation, Global Exception Handling (ProblemDetail), and OpenAPI 3.0"
        )
)
public class ValidationAndOpenApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ValidationAndOpenApiApplication.class, args);
    }
}
