package com.varsha.eventmanagementticketingplatform.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        String bookingReference,
        Long eventId,
        BigDecimal totalAmount,
        String status,
        LocalDateTime expiresAt
) {}