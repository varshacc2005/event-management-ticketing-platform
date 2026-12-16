package com.varsha.eventmanagementticketingplatform.analytics.service;

import com.varsha.eventmanagementticketingplatform.analytics.dto.AnalyticsSummaryResponse;
import com.varsha.eventmanagementticketingplatform.analytics.dto.EventAnalyticsResponse;
import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.feedback.entity.Feedback;
import com.varsha.eventmanagementticketingplatform.feedback.repository.FeedbackRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final FeedbackRepository feedbackRepository;

    public AnalyticsService(UserRepository userRepository,
                            EventRepository eventRepository,
                            BookingRepository bookingRepository,
                            FeedbackRepository feedbackRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional(readOnly = true)
    public List<EventAnalyticsResponse> getEventAnalytics(String email) {
        User organiser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (organiser.getRole() != Role.ORGANISER) {
            throw new AccessDeniedException("Only organisers can view this analytics");
        }

        List<Event> events = eventRepository.findByOrganiser(organiser);
        if (events.isEmpty()) {
            return List.of();
        }

        List<Long> eventIds = events.stream().map(Event::getId).toList();

        Map<Long, List<Booking>> bookingsByEvent = bookingRepository.findByEventIdIn(eventIds)
                .stream()
                .collect(Collectors.groupingBy(b -> b.getEvent().getId()));

        Map<Long, List<Feedback>> feedbackByEvent = feedbackRepository.findByEventIdIn(eventIds)
                .stream()
                .collect(Collectors.groupingBy(f -> f.getEvent().getId()));

        return events.stream().map(event -> {
            List<Booking> bookings = bookingsByEvent.getOrDefault(event.getId(), List.of());

            List<Booking> confirmed = bookings.stream()
                    .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                    .toList();

            BigDecimal revenue = confirmed.stream()
                    .map(Booking::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<Feedback> feedback = feedbackByEvent.getOrDefault(event.getId(), List.of());

            double averageRating = feedback.stream()
                    .mapToInt(Feedback::getRating)
                    .average()
                    .orElse(0.0);

            return new EventAnalyticsResponse(
                    event.getId(),
                    event.getTitle(),
                    event.getStatus().name(),
                    bookings.size(),
                    confirmed.size(),
                    revenue,
                    averageRating,
                    feedback.size()
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsSummaryResponse getSummary(String email) {
        List<EventAnalyticsResponse> analytics = getEventAnalytics(email);

        long bookings = analytics.stream()
                .mapToLong(EventAnalyticsResponse::totalBookings).sum();

        long confirmed = analytics.stream()
                .mapToLong(EventAnalyticsResponse::confirmedBookings).sum();

        BigDecimal revenue = analytics.stream()
                .map(EventAnalyticsResponse::totalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AnalyticsSummaryResponse(
                analytics.size(), bookings, confirmed, revenue
        );
    }
}
