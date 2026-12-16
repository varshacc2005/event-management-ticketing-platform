package com.varsha.eventmanagementticketingplatform.ticket.dto;

import java.math.BigDecimal;

public record TicketCategoryResponse(
        Long id,
        Long eventId,
        String name,
        String description,
        BigDecimal price,
        Integer totalQuantity,
        Integer availableQuantity
) {}