package com.varsha.eventmanagementticketingplatform.booking.service;

import com.varsha.eventmanagementticketingplatform.booking.dto.BookingResponse;
import com.varsha.eventmanagementticketingplatform.booking.dto.CreateBookingRequest;
import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingItem;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingItemRepository;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketCategoryRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketCategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            BookingItemRepository bookingItemRepository,
            TicketCategoryRepository categoryRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request, String attendeeEmail) {

        User attendee = userRepository.findByEmail(attendeeEmail)
                .orElseThrow(() -> new IllegalArgumentException("Attendee not found"));

        if (attendee.getRole() != Role.ATTENDEE) {
            throw new AccessDeniedException("Only attendees can create bookings");
        }

        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Bookings are allowed only for published events");
        }

        // Aggregate duplicate category lines in deterministic order to avoid double-locking.
        Map<Long, Integer> quantitiesByCategory = new LinkedHashMap<>();
        for (CreateBookingRequest.BookingLineRequest line : request.items()) {
            quantitiesByCategory.merge(line.categoryId(), line.quantity(), Integer::sum);
        }

        Booking booking = new Booking();
        booking.setBookingReference("BK-" + UUID.randomUUID());
        booking.setAttendee(attendee);
        booking.setEvent(event);
        booking.setStatus(BookingStatus.PENDING);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        BigDecimal total = BigDecimal.ZERO;

        // Save the booking first so its ID is available for booking items.
        booking.setTotalAmount(BigDecimal.ZERO);
        booking = bookingRepository.save(booking);

        for (Map.Entry<Long, Integer> entry : quantitiesByCategory.entrySet()) {
            Long categoryId = entry.getKey();
            Integer quantity = entry.getValue();

            TicketCategory category = categoryRepository.findByIdForUpdate(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket category not found: " + categoryId));

            if (!category.getEvent().getId().equals(event.getId())) {
                throw new IllegalArgumentException("Ticket category does not belong to this event");
            }

            if (category.getAvailableQuantity() < quantity) {
                throw new IllegalStateException("Not enough tickets available for: " + category.getName());
            }

            BigDecimal subtotal = category.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            BookingItem item = new BookingItem();
            item.setBooking(booking);
            item.setTicketCategory(category);
            item.setQuantity(quantity);
            item.setUnitPrice(category.getPrice());
            item.setSubtotal(subtotal);

            bookingItemRepository.save(item);

            category.setAvailableQuantity(category.getAvailableQuantity() - quantity);
            categoryRepository.save(category);

            total = total.add(subtotal);
        }

        booking.setTotalAmount(total);
        bookingRepository.save(booking);

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                event.getId(),
                booking.getTotalAmount(),
                booking.getStatus().name(),
                booking.getExpiresAt()
        );
    }
}