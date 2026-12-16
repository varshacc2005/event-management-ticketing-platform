package com.varsha.eventmanagementticketingplatform.ticket.controller;

import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketResponse;
import com.varsha.eventmanagementticketingplatform.ticket.service.TicketService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/my")
    public Page<TicketResponse> getMyTickets(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return ticketService.getMyTickets(userDetails.getUsername(), PageRequest.of(safePage, safeSize));
    }
}
