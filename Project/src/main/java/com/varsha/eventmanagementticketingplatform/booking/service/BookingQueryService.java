package com.varsha.eventmanagementticketingplatform.booking.service;

import com.varsha.eventmanagementticketingplatform.booking.dto.BookingResponse;
import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingItemRepository;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingQueryService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final UserRepository userRepository;

    public BookingQueryService(
            BookingRepository bookingRepository,
            BookingItemRepository bookingItemRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookings(String email, Pageable pageable) {
        User attendee = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        int safePage = pageable != null ? Math.max(0, pageable.getPageNumber()) : 0;
        int safeSize = pageable != null ? Math.min(Math.max(1, pageable.getPageSize()), 100) : 20;

        return bookingRepository.findByAttendeeOrderByCreatedAtDesc(
                        attendee, PageRequest.of(safePage, safeSize))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public BookingDetailsResponse getBookingById(Long bookingId, String email) {
        User requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = booking.getAttendee().getId().equals(requester.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to view this booking");
        }

        List<BookingItemResponse> items = bookingItemRepository.findByBookingId(bookingId)
                .stream()
                .map(item -> new BookingItemResponse(
                        item.getTicketCategory().getId(),
                        item.getTicketCategory().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new BookingDetailsResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getEvent().getId(),
                booking.getEvent().getTitle(),
                booking.getTotalAmount(),
                booking.getStatus().name(),
                booking.getExpiresAt(),
                booking.getCreatedAt(),
                items
        );
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getEvent().getId(),
                booking.getTotalAmount(),
                booking.getStatus().name(),
                booking.getExpiresAt()
        );
    }

    public record BookingItemResponse(
            Long categoryId,
            String categoryName,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}

    public record BookingDetailsResponse(
            Long bookingId,
            String bookingReference,
            Long eventId,
            String eventTitle,
            BigDecimal totalAmount,
            String status,
            LocalDateTime expiresAt,
            LocalDateTime createdAt,
            List<BookingItemResponse> items
    ) {}
}
