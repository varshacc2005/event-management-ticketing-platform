package com.varsha.eventmanagementticketingplatform.feedback.service;

import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.feedback.dto.*;
import com.varsha.eventmanagementticketingplatform.feedback.entity.Feedback;
import com.varsha.eventmanagementticketingplatform.feedback.repository.FeedbackRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           BookingRepository bookingRepository,
                           EventRepository eventRepository,
                           UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FeedbackResponse submitFeedback(Long eventId,
                                           FeedbackRequest request,
                                           String email) {
        User attendee = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (attendee.getRole() != Role.ATTENDEE) {
            throw new AccessDeniedException("Only attendees can submit feedback");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (event.getStatus() != EventStatus.COMPLETED) {
            throw new IllegalStateException("Feedback is available only after event completion");
        }

        boolean eligible = bookingRepository.existsByAttendeeIdAndEventIdAndStatus(
                attendee.getId(), eventId, BookingStatus.CONFIRMED);

        if (!eligible) {
            throw new AccessDeniedException(
                    "A confirmed booking is required to submit feedback");
        }

        if (feedbackRepository.existsByEventIdAndAttendeeId(eventId, attendee.getId())) {
            throw new IllegalStateException("Feedback already submitted for this event");
        }

        Feedback feedback = new Feedback();
        feedback.setEvent(event);
        feedback.setAttendee(attendee);
        feedback.setRating(request.rating());
        feedback.setComment(request.comment());

        Feedback saved = feedbackRepository.save(feedback);

        return new FeedbackResponse(
                saved.getId(), eventId, attendee.getName(),
                saved.getRating(), saved.getComment(), saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<FeedbackResponse> getEventFeedback(Long eventId, Pageable pageable) {
        return feedbackRepository.findByEventIdOrderByCreatedAtDesc(eventId, pageable)
                .map(this::toResponse);
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse(
                feedback.getId(),
                feedback.getEvent().getId(),
                feedback.getAttendee().getName(),
                feedback.getRating(),
                feedback.getComment(),
                feedback.getCreatedAt()
        );
    }
}
