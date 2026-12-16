package com.varsha.eventmanagementticketingplatform.event.service;

import com.varsha.eventmanagementticketingplatform.event.dto.EventRequest;
import com.varsha.eventmanagementticketingplatform.event.dto.EventResponse;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request, String email) {
        validateDates(request);

        User organiser = findUser(email);
        requireRole(organiser, Role.ORGANISER);

        Event event = new Event();
        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        event.setOrganiser(organiser);
        event.setStatus(EventStatus.PENDING);

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request, String organiserEmail) {
        validateDates(request);

        User organiser = findUser(organiserEmail);
        requireRole(organiser, Role.ORGANISER);

        Event event = findEvent(id);
        if (!event.getOrganiser().getId().equals(organiser.getId())) {
            throw new AccessDeniedException("You can only edit your own events");
        }

        if (event.getStatus() != EventStatus.PENDING && event.getStatus() != EventStatus.APPROVED) {
            throw new IllegalStateException("Only pending or approved events can be edited");
        }

        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        if (event.getStatus() == EventStatus.APPROVED) {
            event.setStatus(EventStatus.PENDING);
            event.setApprovedBy(null);
            event.setApprovedAt(null);
        }

        return toResponse(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id, String viewerEmail) {
        Event event = findEvent(id);
        if (event.getStatus() != EventStatus.PUBLISHED && event.getStatus() != EventStatus.COMPLETED) {
            User viewer = findUser(viewerEmail);
            boolean isAdmin = viewer.getRole() == Role.ADMIN;
            boolean isOwner = event.getOrganiser().getId().equals(viewer.getId());
            if (!isAdmin && !isOwner) {
                throw new AccessDeniedException("You are not authorized to view this event");
            }
        }
        return toResponse(event);
    }

    @Transactional
    public EventResponse approveEvent(Long id, String adminEmail) {
        User admin = findUser(adminEmail);
        requireRole(admin, Role.ADMIN);

        Event event = findEvent(id);
        if (event.getStatus() != EventStatus.PENDING) {
            throw new IllegalStateException("Only pending events can be approved");
        }

        event.setApprovedBy(admin);
        event.setApprovedAt(LocalDateTime.now());
        event.setStatus(EventStatus.APPROVED);

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse rejectEvent(Long id, String adminEmail) {
        User admin = findUser(adminEmail);
        requireRole(admin, Role.ADMIN);

        Event event = findEvent(id);
        if (event.getStatus() != EventStatus.PENDING) {
            throw new IllegalStateException("Only pending events can be rejected");
        }

        event.setApprovedBy(admin);
        event.setApprovedAt(LocalDateTime.now());
        event.setStatus(EventStatus.REJECTED);

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse publishEvent(Long id, String organiserEmail) {
        User organiser = findUser(organiserEmail);
        requireRole(organiser, Role.ORGANISER);

        Event event = findEvent(id);

        if (!event.getOrganiser().getId().equals(organiser.getId())) {
            throw new AccessDeniedException("You can only publish your own events");
        }

        if (event.getStatus() != EventStatus.APPROVED) {
            throw new IllegalStateException("Only approved events can be published");
        }

        event.setStatus(EventStatus.PUBLISHED);
        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse cancelEvent(Long id, String actorEmail) {
        User actor = findUser(actorEmail);
        Event event = findEvent(id);

        boolean isAdmin = actor.getRole() == Role.ADMIN;
        boolean isOwner = actor.getRole() == Role.ORGANISER
                && event.getOrganiser().getId().equals(actor.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to cancel this event");
        }

        if (event.getStatus() == EventStatus.COMPLETED || event.getStatus() == EventStatus.CANCELLED) {
            throw new IllegalStateException("Completed or already cancelled events cannot be cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse completeEvent(Long id, String actorEmail) {
        User actor = findUser(actorEmail);
        Event event = findEvent(id);

        boolean isAdmin = actor.getRole() == Role.ADMIN;
        boolean isOwner = actor.getRole() == Role.ORGANISER
                && event.getOrganiser().getId().equals(actor.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to complete this event");
        }

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Only published events can be marked as completed");
        }

        event.setStatus(EventStatus.COMPLETED);
        return toResponse(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatus.PUBLISHED, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getMyEvents(String email, Pageable pageable) {
        User organiser = findUser(email);
        requireRole(organiser, Role.ORGANISER);

        return eventRepository.findByOrganiser(organiser, pageable)
                .map(this::toResponse);
    }

    private void validateDates(EventRequest request) {
        if (!request.endDate().isAfter(request.startDate())) {
            throw new IllegalArgumentException("Event end date must be after start date");
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + id));
    }

    private void requireRole(User user, Role expectedRole) {
        if (user.getRole() != expectedRole) {
            throw new AccessDeniedException(
                    "Access denied. Required role: " + expectedRole);
        }
    }

    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getVenue(),
                event.getStartDate(),
                event.getEndDate(),
                event.getStatus().name(),
                event.getOrganiser().getId()
        );
    }
}
