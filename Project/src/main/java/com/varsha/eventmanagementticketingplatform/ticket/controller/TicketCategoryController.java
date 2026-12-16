package com.varsha.eventmanagementticketingplatform.ticket.controller;

import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryRequest;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketCategoryResponse;
import com.varsha.eventmanagementticketingplatform.ticket.service.TicketCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/categories")
public class TicketCategoryController {

    private final TicketCategoryService categoryService;

    public TicketCategoryController(TicketCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketCategoryResponse createCategory(
            @PathVariable Long eventId,
            @Valid @RequestBody TicketCategoryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return categoryService.createCategory(eventId, request, userDetails.getUsername());
    }

    @PutMapping("/{categoryId}")
    public TicketCategoryResponse updateCategory(
            @PathVariable Long eventId,
            @PathVariable Long categoryId,
            @Valid @RequestBody TicketCategoryRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return categoryService.updateCategory(eventId, categoryId, request, userDetails.getUsername());
    }

    @GetMapping
    public List<TicketCategoryResponse> getCategories(@PathVariable Long eventId) {
        return categoryService.getCategoryResponses(eventId);
    }
}
