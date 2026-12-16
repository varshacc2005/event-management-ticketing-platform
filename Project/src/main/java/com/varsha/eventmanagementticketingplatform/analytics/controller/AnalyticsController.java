package com.varsha.eventmanagementticketingplatform.analytics.controller;

import com.varsha.eventmanagementticketingplatform.analytics.dto.*;
import com.varsha.eventmanagementticketingplatform.analytics.service.AnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/analytics/organiser")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/events")
    public List<EventAnalyticsResponse> getEventAnalytics(
            @AuthenticationPrincipal UserDetails userDetails) {
        return analyticsService.getEventAnalytics(userDetails.getUsername());
    }

    @GetMapping("/summary")
    public AnalyticsSummaryResponse getSummary(
            @AuthenticationPrincipal UserDetails userDetails) {
        return analyticsService.getSummary(userDetails.getUsername());
    }
}
