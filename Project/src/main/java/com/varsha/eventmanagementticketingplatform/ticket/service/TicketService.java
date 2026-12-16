package com.varsha.eventmanagementticketingplatform.ticket.service;

import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingItemRepository;
import com.varsha.eventmanagementticketingplatform.ticket.dto.TicketResponse;
import com.varsha.eventmanagementticketingplatform.ticket.entity.*;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final BookingItemRepository bookingItemRepository;

    public TicketService(TicketRepository ticketRepository,
                         BookingItemRepository bookingItemRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @Transactional
    public void generateTickets(Booking booking) {

        var items = bookingItemRepository.findByBookingId(booking.getId());
        List<Ticket> tickets = new ArrayList<>();

        for (var item : items) {
            for (int i = 0; i < item.getQuantity(); i++) {
                String code = "TKT-" + UUID.randomUUID();
                Ticket ticket = new Ticket();
                ticket.setBooking(booking);
                ticket.setTicketCategory(item.getTicketCategory());
                ticket.setTicketCode(code);
                ticket.setQrPayload(code);
                ticket.setStatus(TicketStatus.ACTIVE);
                tickets.add(ticket);
            }
        }

        ticketRepository.saveAll(tickets);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getMyTickets(String email, Pageable pageable) {
        return ticketRepository
                .findByBookingAttendeeEmailOrderByIssuedAtDesc(email, pageable)
                .map(this::toResponse);
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketCode(),
                ticket.getQrPayload(),
                ticket.getBooking().getId(),
                ticket.getBooking().getEvent().getId(),
                ticket.getTicketCategory().getName(),
                ticket.getStatus().name(),
                ticket.getIssuedAt()
        );
    }
}
