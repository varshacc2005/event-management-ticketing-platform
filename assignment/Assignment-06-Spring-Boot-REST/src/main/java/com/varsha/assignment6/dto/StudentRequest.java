package com.varsha.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Request payload for creating or replacing a student")
public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        @Schema(example = "Aarav Sharma")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Schema(example = "aarav.sharma@example.com")
        String email,

        @NotBlank(message = "Department is required")
        @Schema(example = "Computer Science")
        String department,

        @NotNull(message = "Semester is required")
        @Min(value = 1, message = "Semester must be between 1 and 8")
        @Max(value = 8, message = "Semester must be between 1 and 8")
        @Schema(example = "4")
        Integer semester
) {}
