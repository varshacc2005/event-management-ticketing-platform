package com.varsha.eventmanagementticketingplatform.checkin.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckInRequest(
    @NotBlank String qrPayload
) {}
