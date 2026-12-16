package com.varsha.eventmanagementticketingplatform.event.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotBlank @Size(max = 255) String venue,
        @NotNull @Future LocalDateTime startDate,
        @NotNull @Future LocalDateTime endDate
) {}
