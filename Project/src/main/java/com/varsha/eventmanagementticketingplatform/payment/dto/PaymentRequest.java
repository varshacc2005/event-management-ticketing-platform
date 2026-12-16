package com.varsha.eventmanagementticketingplatform.payment.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
    @NotNull Boolean successful
) {}
