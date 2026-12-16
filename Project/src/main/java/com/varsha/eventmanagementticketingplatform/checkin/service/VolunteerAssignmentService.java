package com.varsha.eventmanagementticketingplatform.checkin.service;

import com.varsha.eventmanagementticketingplatform.checkin.entity.VolunteerAssignment;
import com.varsha.eventmanagementticketingplatform.checkin.repository.VolunteerAssignmentRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.repository.EventRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VolunteerAssignmentService {

    private final VolunteerAssignmentRepository assignmentRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public VolunteerAssignmentService(
            VolunteerAssignmentRepository assignmentRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public VolunteerAssignment assignVolunteer(
            Long eventId, Long volunteerId, String organiserEmail) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (!event.getOrganiser().getEmail().equalsIgnoreCase(organiserEmail)) {
            throw new AccessDeniedException("You can only assign volunteers to your own events");
        }

        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found"));

        if (volunteer.getRole() != Role.VOLUNTEER) {
            throw new IllegalArgumentException("Selected user is not a volunteer");
        }

        if (assignmentRepository.existsByEventIdAndVolunteerId(eventId, volunteerId)) {
            throw new IllegalStateException("Volunteer is already assigned to this event");
        }

        VolunteerAssignment assignment = new VolunteerAssignment();
        assignment.setEvent(event);
        assignment.setVolunteer(volunteer);

        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<VolunteerAssignmentResponse> getMyAssignmentResponses(String email) {
        return assignmentRepository.findByVolunteerEmail(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerAssignmentResponse> getEventVolunteers(Long eventId, String requesterEmail) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        boolean isAdmin = requester.getRole() == Role.ADMIN;
        boolean isOwner = requester.getRole() == Role.ORGANISER
                && event.getOrganiser().getId().equals(requester.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You are not authorized to view volunteers for this event");
        }

        return assignmentRepository.findByEventId(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerAssignmentResponse toResponse(VolunteerAssignment assignment) {
        return new VolunteerAssignmentResponse(
                assignment.getId(),
                assignment.getEvent().getId(),
                assignment.getEvent().getTitle(),
                assignment.getVolunteer().getId(),
                assignment.getVolunteer().getName(),
                assignment.getVolunteer().getEmail(),
                assignment.getAssignedAt()
        );
    }

    public record VolunteerAssignmentResponse(
            Long assignmentId,
            Long eventId,
            String eventTitle,
            Long volunteerId,
            String volunteerName,
            String volunteerEmail,
            LocalDateTime assignedAt
    ) {}
}
