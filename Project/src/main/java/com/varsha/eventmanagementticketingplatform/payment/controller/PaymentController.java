package com.varsha.eventmanagementticketingplatform.payment.controller;

import com.varsha.eventmanagementticketingplatform.payment.dto.PaymentRequest;
import com.varsha.eventmanagementticketingplatform.payment.dto.PaymentResponse;
import com.varsha.eventmanagementticketingplatform.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{bookingId}/simulate")
    public PaymentResponse simulatePayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return paymentService.simulatePayment(
                bookingId, request, userDetails.getUsername()
        );
    }

    @GetMapping("/my")
    public Page<PaymentResponse> getMyPayments(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return paymentService.getMyPayments(userDetails.getUsername(), PageRequest.of(safePage, safeSize));
    }

    @GetMapping("/booking/{bookingId}")
    public PaymentResponse getPaymentByBookingId(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return paymentService.getPaymentByBookingId(bookingId, userDetails.getUsername());
    }
}
