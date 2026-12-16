package com.varsha.eventmanagementticketingplatform.payment.service;

import com.varsha.eventmanagementticketingplatform.booking.entity.*;
import com.varsha.eventmanagementticketingplatform.booking.repository.*;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.payment.dto.*;
import com.varsha.eventmanagementticketingplatform.payment.entity.*;
import com.varsha.eventmanagementticketingplatform.payment.repository.PaymentRepository;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketCategoryRepository;
import com.varsha.eventmanagementticketingplatform.ticket.service.TicketService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketCategoryRepository categoryRepository;
    private final PaymentRepository paymentRepository;
    private final TicketService ticketService;
    private final UserRepository userRepository;

    public PaymentService(
            BookingRepository bookingRepository,
            BookingItemRepository bookingItemRepository,
            TicketCategoryRepository categoryRepository,
            PaymentRepository paymentRepository,
            TicketService ticketService,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.categoryRepository = categoryRepository;
        this.paymentRepository = paymentRepository;
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    @Transactional
    public PaymentResponse simulatePayment(Long bookingId,
                                            PaymentRequest request,
                                            String attendeeEmail) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (!booking.getAttendee().getEmail().equalsIgnoreCase(attendeeEmail)) {
            throw new AccessDeniedException("You cannot pay for another user's booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Only pending bookings can be paid");
        }

        if (booking.getEvent().getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Event is not open for payment");
        }

        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Booking has expired");
        }

        if (paymentRepository.findByBookingId(bookingId).isPresent()) {
            throw new IllegalStateException("Payment has already been attempted");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setTransactionReference("TXN-" + UUID.randomUUID());

        if (Boolean.TRUE.equals(request.successful())) {
            payment.setStatus(PaymentStatus.SUCCESS);
            booking.setStatus(BookingStatus.CONFIRMED);
            ticketService.generateTickets(booking);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            booking.setStatus(BookingStatus.CANCELLED);

            var items = bookingItemRepository.findByBookingId(bookingId);

            for (var item : items) {
                TicketCategory category = categoryRepository
                        .findByIdForUpdate(item.getTicketCategory().getId())
                        .orElseThrow(() -> new IllegalStateException("Ticket category not found"));

                category.setAvailableQuantity(
                        category.getAvailableQuantity() + item.getQuantity()
                );

                categoryRepository.save(category);
            }
        }

        paymentRepository.save(payment);
        bookingRepository.save(booking);

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> getMyPayments(String attendeeEmail, Pageable pageable) {
        return paymentRepository.findByBookingAttendeeEmailOrderByCreatedAtDesc(attendeeEmail, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long bookingId, String email) {
        User requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for booking: " + bookingId));

        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = payment.getBooking().getAttendee().getId().equals(requester.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to view this payment");
        }

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getTransactionReference(),
                payment.getAmount(),
                payment.getStatus().name(),
                payment.getBooking().getStatus().name(),
                payment.getCreatedAt()
        );
    }
}
