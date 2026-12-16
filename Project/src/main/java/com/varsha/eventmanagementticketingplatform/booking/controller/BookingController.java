package com.varsha.eventmanagementticketingplatform.booking.controller;

import com.varsha.eventmanagementticketingplatform.booking.dto.BookingResponse;
import com.varsha.eventmanagementticketingplatform.booking.dto.CreateBookingRequest;
import com.varsha.eventmanagementticketingplatform.booking.service.BookingQueryService;
import com.varsha.eventmanagementticketingplatform.booking.service.BookingQueryService.BookingDetailsResponse;
import com.varsha.eventmanagementticketingplatform.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingQueryService bookingQueryService;

    public BookingController(
            BookingService bookingService,
            BookingQueryService bookingQueryService) {
        this.bookingService = bookingService;
        this.bookingQueryService = bookingQueryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return bookingService.createBooking(
                request,
                userDetails.getUsername()
        );
    }

    @GetMapping("/my")
    public Page<BookingResponse> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return bookingQueryService.getMyBookings(
                userDetails.getUsername(), PageRequest.of(safePage, safeSize));
    }

    @GetMapping("/{id}")
    public BookingDetailsResponse getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        return bookingQueryService.getBookingById(id, userDetails.getUsername());
    }
}
