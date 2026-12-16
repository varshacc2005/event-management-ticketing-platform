package com.varsha.eventmanagementticketingplatform.checkin.controller;

import com.varsha.eventmanagementticketingplatform.checkin.entity.VolunteerAssignment;
import com.varsha.eventmanagementticketingplatform.checkin.service.VolunteerAssignmentService;
import com.varsha.eventmanagementticketingplatform.checkin.service.VolunteerAssignmentService.VolunteerAssignmentResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class VolunteerAssignmentController {

    private final VolunteerAssignmentService assignmentService;

    public VolunteerAssignmentController(VolunteerAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/api/events/{eventId}/volunteers/{volunteerId}")
    public Long assignVolunteer(
            @PathVariable Long eventId,
            @PathVariable Long volunteerId,
            @AuthenticationPrincipal UserDetails userDetails) {

        VolunteerAssignment assignment = assignmentService.assignVolunteer(
                eventId, volunteerId, userDetails.getUsername());

        return assignment.getId();
    }

    @GetMapping("/api/events/{eventId}/volunteers")
    public List<VolunteerAssignmentResponse> getEventVolunteers(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return assignmentService.getEventVolunteers(eventId, userDetails.getUsername());
    }

    @GetMapping("/api/volunteers/my-assignments")
    public List<VolunteerAssignmentResponse> getMyAssignments(
            @AuthenticationPrincipal UserDetails userDetails) {
        return assignmentService.getMyAssignmentResponses(userDetails.getUsername());
    }
}
