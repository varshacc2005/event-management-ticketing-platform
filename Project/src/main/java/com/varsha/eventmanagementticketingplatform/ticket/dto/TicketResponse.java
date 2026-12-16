package com.varsha.eventmanagementticketingplatform.ticket.dto;

import java.time.LocalDateTime;

public record TicketResponse(
    Long ticketId,
    String ticketCode,
    String qrPayload,
    Long bookingId,
    Long eventId,
    String categoryName,
    String status,
    LocalDateTime issuedAt
) {}
