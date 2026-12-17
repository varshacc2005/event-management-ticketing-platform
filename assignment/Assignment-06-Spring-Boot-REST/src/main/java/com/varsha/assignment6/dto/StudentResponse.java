package com.varsha.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student response payload")
public record StudentResponse(
        Long id,
        String name,
        String email,
        String department,
        Integer semester
) {}
