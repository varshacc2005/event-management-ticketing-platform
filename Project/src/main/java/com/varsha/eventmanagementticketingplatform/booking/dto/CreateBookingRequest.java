package com.varsha.eventmanagementticketingplatform.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CreateBookingRequest(
        @NotNull Long eventId,
        @NotEmpty List<@Valid BookingLineRequest> items
) {
    public record BookingLineRequest(
            @NotNull Long categoryId,
            @NotNull @Positive Integer quantity
    ) {}
}