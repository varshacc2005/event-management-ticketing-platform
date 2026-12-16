package com.varsha.eventmanagementticketingplatform.analytics.dto;

import java.math.BigDecimal;

public record AnalyticsSummaryResponse(
    long totalEvents,
    long totalBookings,
    long confirmedBookings,
    BigDecimal totalRevenue
) {}
