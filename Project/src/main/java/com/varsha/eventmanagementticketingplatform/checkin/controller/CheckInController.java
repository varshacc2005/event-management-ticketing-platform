package com.varsha.eventmanagementticketingplatform.checkin.controller;

import com.varsha.eventmanagementticketingplatform.checkin.dto.CheckInRequest;
import com.varsha.eventmanagementticketingplatform.checkin.dto.CheckInResponse;
import com.varsha.eventmanagementticketingplatform.checkin.service.CheckInService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/check-ins")
@Validated
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @GetMapping("/verify")
    public CheckInResponse validateTicket(
            @RequestParam @NotBlank String qrPayload,
            @AuthenticationPrincipal UserDetails userDetails) {
        return checkInService.validateTicket(qrPayload, userDetails.getUsername());
    }

    @PostMapping("/verify")
    public CheckInResponse verifyTicket(
            @Valid @RequestBody CheckInRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return checkInService.verifyTicket(
                request.qrPayload(), userDetails.getUsername()
        );
    }
}
