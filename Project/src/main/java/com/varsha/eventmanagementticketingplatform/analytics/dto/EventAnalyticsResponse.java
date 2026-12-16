package com.varsha.eventmanagementticketingplatform.analytics.dto;

import java.math.BigDecimal;

public record EventAnalyticsResponse(
    Long eventId,
    String eventTitle,
    String eventStatus,
    long totalBookings,
    long confirmedBookings,
    BigDecimal totalRevenue,
    double averageRating,
    long feedbackCount
) {}
