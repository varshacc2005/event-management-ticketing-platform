package com.varsha.eventmanagementticketingplatform.feedback;

import com.varsha.eventmanagementticketingplatform.analytics.dto.AnalyticsSummaryResponse;
import com.varsha.eventmanagementticketingplatform.analytics.service.AnalyticsService;
import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.feedback.dto.FeedbackRequest;
import com.varsha.eventmanagementticketingplatform.feedback.dto.FeedbackResponse;
import com.varsha.eventmanagementticketingplatform.feedback.entity.Feedback;
import com.varsha.eventmanagementticketingplatform.feedback.repository.FeedbackRepository;
import com.varsha.eventmanagementticketingplatform.feedback.service.FeedbackService;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackAndAnalyticsUnitTests {

    @Mock private FeedbackRepository feedbackRepository;
    @Mock private BookingRepository bookingRepository;
    @Mock private EventRepository eventRepository;
    @Mock private UserRepository userRepository;

    @Test
    void feedbackRequiresCompletedEventAndConfirmedBooking() {
        FeedbackService service = new FeedbackService(
                feedbackRepository, bookingRepository, eventRepository, userRepository);

        User attendee = makeUser(1L, "att@test.com", Role.ATTENDEE);
        User org = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event completed = new Event();
        completed.setId(10L);
        completed.setOrganiser(org);
        completed.setStatus(EventStatus.COMPLETED);

        when(userRepository.findByEmail("att@test.com")).thenReturn(Optional.of(attendee));
        when(eventRepository.findById(10L)).thenReturn(Optional.of(completed));
        when(bookingRepository.existsByAttendeeIdAndEventIdAndStatus(1L, 10L, BookingStatus.CONFIRMED))
                .thenReturn(false);

        FeedbackRequest req = new FeedbackRequest(5, "Great event!");

        // No confirmed booking -> AccessDeniedException
        assertThrows(AccessDeniedException.class,
                () -> service.submitFeedback(10L, req, "att@test.com"));

        // Eligible attendee succeeds
        when(bookingRepository.existsByAttendeeIdAndEventIdAndStatus(1L, 10L, BookingStatus.CONFIRMED))
                .thenReturn(true);
        when(feedbackRepository.existsByEventIdAndAttendeeId(10L, 1L)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0));

        FeedbackResponse res = service.submitFeedback(10L, req, "att@test.com");
        assertEquals(5, res.rating());
        assertEquals("Great event!", res.comment());
    }

    @Test
    void analyticsEnforcesOrganiserOwnershipAndAggregatesCorrectly() {
        AnalyticsService service = new AnalyticsService(
                userRepository, eventRepository, bookingRepository, feedbackRepository);

        User attendee = makeUser(1L, "att@test.com", Role.ATTENDEE);
        User org = makeUser(2L, "org@test.com", Role.ORGANISER);
        Event event = new Event();
        event.setId(10L);
        event.setTitle("Conf");
        event.setOrganiser(org);
        event.setStatus(EventStatus.COMPLETED);

        Booking confirmed = new Booking();
        confirmed.setEvent(event);
        confirmed.setStatus(BookingStatus.CONFIRMED);
        confirmed.setTotalAmount(new BigDecimal("250.00"));

        Booking cancelled = new Booking();
        cancelled.setEvent(event);
        cancelled.setStatus(BookingStatus.CANCELLED);
        cancelled.setTotalAmount(new BigDecimal("100.00"));

        Feedback fb = new Feedback();
        fb.setEvent(event);
        fb.setRating(4);

        when(userRepository.findByEmail("att@test.com")).thenReturn(Optional.of(attendee));
        when(userRepository.findByEmail("org@test.com")).thenReturn(Optional.of(org));
        when(eventRepository.findByOrganiser(org)).thenReturn(List.of(event));
        when(bookingRepository.findByEventIdIn(List.of(10L))).thenReturn(List.of(confirmed, cancelled));
        when(feedbackRepository.findByEventIdIn(List.of(10L))).thenReturn(List.of(fb));

        assertThrows(AccessDeniedException.class, () -> service.getSummary("att@test.com"));

        AnalyticsSummaryResponse summary = service.getSummary("org@test.com");
        assertEquals(1, summary.totalEvents());
        assertEquals(2, summary.totalBookings());
        assertEquals(1, summary.confirmedBookings());
        assertEquals(new BigDecimal("250.00"), summary.totalRevenue());
    }

    private User makeUser(Long id, String email, Role role) {
        User u = new User();
        u.setId(id);
        u.setName(email);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }
}
