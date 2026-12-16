package com.varsha.eventmanagementticketingplatform.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

public record FeedbackRequest(
    @NotNull @Min(1) @Max(5) Integer rating,
    @Size(max = 1000) String comment
) {}
