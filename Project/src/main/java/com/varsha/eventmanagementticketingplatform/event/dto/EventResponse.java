package com.varsha.eventmanagementticketingplatform.event.dto;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        String description,
        String venue,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String status,
        Long organiserId
) {}
