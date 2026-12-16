package com.varsha.eventmanagementticketingplatform.feedback.dto;

import java.time.LocalDateTime;

public record FeedbackResponse(
    Long feedbackId,
    Long eventId,
    String attendeeName,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {}
