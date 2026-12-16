package com.varsha.eventmanagementticketingplatform.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long paymentId,
    Long bookingId,
    String transactionReference,
    BigDecimal amount,
    String status,
    String bookingStatus,
    LocalDateTime createdAt
) {}
