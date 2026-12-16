package com.varsha.eventmanagementticketingplatform.feedback.controller;

import com.varsha.eventmanagementticketingplatform.feedback.dto.FeedbackRequest;
import com.varsha.eventmanagementticketingplatform.feedback.dto.FeedbackResponse;
import com.varsha.eventmanagementticketingplatform.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events/{eventId}/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public FeedbackResponse submitFeedback(
            @PathVariable Long eventId,
            @Valid @RequestBody FeedbackRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return feedbackService.submitFeedback(
                eventId, request, userDetails.getUsername());
    }

    @GetMapping
    public Page<FeedbackResponse> getFeedback(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return feedbackService.getEventFeedback(eventId, PageRequest.of(safePage, safeSize));
    }
}
