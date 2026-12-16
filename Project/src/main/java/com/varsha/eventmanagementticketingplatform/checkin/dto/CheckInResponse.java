package com.varsha.eventmanagementticketingplatform.checkin.dto;

import java.time.LocalDateTime;

public record CheckInResponse(
    boolean valid,
    String message,
    String ticketCode,
    String eventTitle,
    LocalDateTime checkedInAt
) {}
