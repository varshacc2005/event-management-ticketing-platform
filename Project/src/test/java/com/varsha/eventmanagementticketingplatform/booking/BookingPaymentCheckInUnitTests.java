package com.varsha.eventmanagementticketingplatform.booking;

import com.varsha.eventmanagementticketingplatform.booking.dto.BookingResponse;
import com.varsha.eventmanagementticketingplatform.booking.dto.CreateBookingRequest;
import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingItem;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingItemRepository;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.booking.service.BookingService;
import com.varsha.eventmanagementticketingplatform.checkin.entity.CheckIn;
import com.varsha.eventmanagementticketingplatform.checkin.repository.CheckInRepository;
import com.varsha.eventmanagementticketingplatform.checkin.repository.VolunteerAssignmentRepository;
import com.varsha.eventmanagementticketingplatform.checkin.service.CheckInService;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.payment.dto.PaymentRequest;
import com.varsha.eventmanagementticketingplatform.payment.dto.PaymentResponse;
import com.varsha.eventmanagementticketingplatform.payment.entity.Payment;
import com.varsha.eventmanagementticketingplatform.payment.repository.PaymentRepository;
import com.varsha.eventmanagementticketingplatform.payment.service.PaymentService;
import com.varsha.eventmanagementticketingplatform.ticket.entity.Ticket;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketStatus;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketCategoryRepository;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketRepository;
import com.varsha.eventmanagementticketingplatform.ticket.service.TicketService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingPaymentCheckInUnitTests {

    @Mock private BookingRepository bookingRepository;
    @Mock private BookingItemRepository bookingItemRepository;
    @Mock private TicketCategoryRepository categoryRepository;
    @Mock private EventRepository eventRepository;
    @Mock private UserRepository userRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private TicketRepository ticketRepository;
    @Mock private CheckInRepository checkInRepository;
    @Mock private VolunteerAssignmentRepository assignmentRepository;

    @Test
    void createBookingCalculatesTotalAndPreventsOverbooking() {
        BookingService bookingService = new BookingService(
                bookingRepository, bookingItemRepository, categoryRepository, eventRepository, userRepository);

        User attendee = makeUser(1L, "att@test.com", Role.ATTENDEE);
        User org = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event event = makeEvent(10L, org, EventStatus.PUBLISHED);

        TicketCategory cat = new TicketCategory();
        cat.setEvent(event);
        cat.setName("General");
        cat.setPrice(new BigDecimal("100.00"));
        cat.setTotalQuantity(10);
        cat.setAvailableQuantity(3);

        when(userRepository.findByEmail("att@test.com")).thenReturn(Optional.of(attendee));
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(categoryRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(cat));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // Overbooking rejected
        CreateBookingRequest tooMany = new CreateBookingRequest(
                10L, List.of(new CreateBookingRequest.BookingLineRequest(5L, 5)));
        assertThrows(IllegalStateException.class,
                () -> bookingService.createBooking(tooMany, "att@test.com"));

        // Valid booking deducts inventory and computes total from DB price
        CreateBookingRequest valid = new CreateBookingRequest(
                10L, List.of(new CreateBookingRequest.BookingLineRequest(5L, 2)));
        BookingResponse response = bookingService.createBooking(valid, "att@test.com");

        assertEquals(new BigDecimal("200.00"), response.totalAmount());
        assertEquals("PENDING", response.status());
        assertEquals(1, cat.getAvailableQuantity());
    }

    @Test
    void simulatedPaymentSuccessAndFailureBehavior() {
        TicketService ticketService = mock(TicketService.class);
        PaymentService paymentService = new PaymentService(
                bookingRepository, bookingItemRepository, categoryRepository,
                paymentRepository, ticketService, userRepository);

        User attendee = makeUser(1L, "att@test.com", Role.ATTENDEE);
        User org = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event event = makeEvent(10L, org, EventStatus.PUBLISHED);

        Booking pendingBooking = new Booking();
        pendingBooking.setBookingReference("BK-1");
        pendingBooking.setAttendee(attendee);
        pendingBooking.setEvent(event);
        pendingBooking.setTotalAmount(new BigDecimal("200.00"));
        pendingBooking.setStatus(BookingStatus.PENDING);
        pendingBooking.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        when(bookingRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(pendingBooking));
        when(paymentRepository.findByBookingId(100L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // Other user cannot pay
        assertThrows(AccessDeniedException.class,
                () -> paymentService.simulatePayment(100L, new PaymentRequest(true), "other@test.com"));

        // Success confirms booking and generates tickets
        PaymentResponse success = paymentService.simulatePayment(100L, new PaymentRequest(true), "att@test.com");
        assertEquals("SUCCESS", success.status());
        assertEquals("CONFIRMED", success.bookingStatus());
        verify(ticketService).generateTickets(pendingBooking);

        // Failure cancels booking and restores inventory without generating tickets
        Booking failBooking = new Booking();
        failBooking.setBookingReference("BK-2");
        failBooking.setAttendee(attendee);
        failBooking.setEvent(event);
        failBooking.setTotalAmount(new BigDecimal("100.00"));
        failBooking.setStatus(BookingStatus.PENDING);
        failBooking.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        TicketCategory cat = new TicketCategory();
        cat.setEvent(event);
        cat.setName("VIP");
        cat.setAvailableQuantity(8);

        BookingItem item = new BookingItem();
        item.setBooking(failBooking);
        item.setTicketCategory(cat);
        item.setQuantity(2);

        when(bookingRepository.findByIdForUpdate(200L)).thenReturn(Optional.of(failBooking));
        when(paymentRepository.findByBookingId(200L)).thenReturn(Optional.empty());
        when(bookingItemRepository.findByBookingId(200L)).thenReturn(List.of(item));
        when(categoryRepository.findByIdForUpdate(any())).thenReturn(Optional.of(cat));

        PaymentResponse failed = paymentService.simulatePayment(200L, new PaymentRequest(false), "att@test.com");
        assertEquals("FAILED", failed.status());
        assertEquals("CANCELLED", failed.bookingStatus());
        assertEquals(10, cat.getAvailableQuantity());
        verify(ticketService, never()).generateTickets(failBooking);

        // Expired booking rejected
        Booking expiredBooking = new Booking();
        expiredBooking.setAttendee(attendee);
        expiredBooking.setEvent(event);
        expiredBooking.setStatus(BookingStatus.PENDING);
        expiredBooking.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(bookingRepository.findByIdForUpdate(300L)).thenReturn(Optional.of(expiredBooking));
        assertThrows(IllegalStateException.class,
                () -> paymentService.simulatePayment(300L, new PaymentRequest(true), "att@test.com"));

        // Cancelled event payment rejected
        Event cancelledEvent = makeEvent(11L, org, EventStatus.CANCELLED);
        Booking cancelledEventBooking = new Booking();
        cancelledEventBooking.setAttendee(attendee);
        cancelledEventBooking.setEvent(cancelledEvent);
        cancelledEventBooking.setStatus(BookingStatus.PENDING);
        cancelledEventBooking.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        when(bookingRepository.findByIdForUpdate(400L)).thenReturn(Optional.of(cancelledEventBooking));
        assertThrows(IllegalStateException.class,
                () -> paymentService.simulatePayment(400L, new PaymentRequest(true), "att@test.com"));
    }

    @Test
    void ticketGenerationAndDuplicateCheckInPrevention() {
        TicketService ticketService = new TicketService(ticketRepository, bookingItemRepository);

        Booking booking = new Booking();
        TicketCategory cat = new TicketCategory();
        cat.setName("VIP");
        BookingItem item = new BookingItem();
        item.setBooking(booking);
        item.setTicketCategory(cat);
        item.setQuantity(3);

        when(bookingItemRepository.findByBookingId(any())).thenReturn(List.of(item));

        ticketService.generateTickets(booking);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Ticket>> captor = ArgumentCaptor.forClass(List.class);
        verify(ticketRepository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());
        assertTrue(captor.getValue().stream().allMatch(t -> t.getStatus() == TicketStatus.ACTIVE));

        // Check-in authorization & duplicate check-in
        CheckInService checkInService = new CheckInService(
                ticketRepository, checkInRepository, userRepository, assignmentRepository);

        User volunteer = makeUser(5L, "vol@test.com", Role.VOLUNTEER);
        User org = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event event = makeEvent(10L, org, EventStatus.PUBLISHED);
        booking.setEvent(event);

        Ticket ticket = captor.getValue().get(0);
        ticket.setBooking(booking);

        when(userRepository.findByEmail("vol@test.com")).thenReturn(Optional.of(volunteer));
        when(ticketRepository.findByQrPayloadForUpdate(ticket.getQrPayload())).thenReturn(Optional.of(ticket));
        when(assignmentRepository.existsByEventIdAndVolunteerId(10L, 5L)).thenReturn(false);

        // Unassigned volunteer rejected
        assertThrows(AccessDeniedException.class,
                () -> checkInService.verifyTicket(ticket.getQrPayload(), "vol@test.com"));

        // Assigned volunteer succeeds once, then duplicate rejected
        when(assignmentRepository.existsByEventIdAndVolunteerId(10L, 5L)).thenReturn(true);
        when(checkInRepository.existsByTicketId(any())).thenReturn(false);
        when(checkInRepository.save(any(CheckIn.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = checkInService.verifyTicket(ticket.getQrPayload(), "vol@test.com");
        assertTrue(res.valid());
        assertEquals(TicketStatus.USED, ticket.getStatus());

        assertThrows(IllegalStateException.class,
                () -> checkInService.verifyTicket(ticket.getQrPayload(), "vol@test.com"));
    }

    private User makeUser(Long id, String email, Role role) {
        User u = new User();
        u.setId(id);
        u.setName(email);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    private Event makeEvent(Long id, User organiser, EventStatus status) {
        Event e = new Event();
        e.setId(id);
        e.setOrganiser(organiser);
        e.setTitle("Summit");
        e.setVenue("Arena");
        e.setStartDate(LocalDateTime.now().plusDays(5));
        e.setEndDate(LocalDateTime.now().plusDays(6));
        e.setStatus(status);
        return e;
    }
}
