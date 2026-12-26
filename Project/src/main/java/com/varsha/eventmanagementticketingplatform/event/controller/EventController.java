package com.varsha.eventmanagementticketingplatform.event.controller;

import com.varsha.eventmanagementticketingplatform.event.dto.EventRequest;
import com.varsha.eventmanagementticketingplatform.event.dto.EventResponse;
import com.varsha.eventmanagementticketingplatform.event.service.EventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private static final Logger log = LoggerFactory.getLogger(EventController.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Creating event title={} by organiser={}", request.title(), userDetails.getUsername());
        return eventService.createEvent(request, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    public EventResponse updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.updateEvent(id, request, userDetails.getUsername());
    }

    @GetMapping
    public Page<EventResponse> getPublishedEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        return eventService.getPublishedEvents(
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "startDate")));
    }

    @GetMapping("/my")
    public Page<EventResponse> getMyEvents(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return eventService.getMyEvents(
                userDetails.getUsername(),
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @GetMapping("/{id}")
    public EventResponse getEventById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.getEventById(id, userDetails.getUsername());
    }

    @PatchMapping("/{id}/approve")
    public EventResponse approveEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.approveEvent(id, userDetails.getUsername());
    }

    @PatchMapping("/{id}/reject")
    public EventResponse rejectEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.rejectEvent(id, userDetails.getUsername());
    }

    @PatchMapping("/{id}/publish")
    public EventResponse publishEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.publishEvent(id, userDetails.getUsername());
    }

    @PatchMapping("/{id}/cancel")
    public EventResponse cancelEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.cancelEvent(id, userDetails.getUsername());
    }

    @PatchMapping("/{id}/complete")
    public EventResponse completeEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return eventService.completeEvent(id, userDetails.getUsername());
    }
}
