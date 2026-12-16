package com.varsha.eventmanagementticketingplatform.checkin.service;

import com.varsha.eventmanagementticketingplatform.checkin.dto.*;
import com.varsha.eventmanagementticketingplatform.checkin.entity.CheckIn;
import com.varsha.eventmanagementticketingplatform.checkin.repository.CheckInRepository;
import com.varsha.eventmanagementticketingplatform.checkin.repository.VolunteerAssignmentRepository;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.ticket.entity.*;
import com.varsha.eventmanagementticketingplatform.ticket.repository.TicketRepository;
import com.varsha.eventmanagementticketingplatform.user.entity.*;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class CheckInService {

    private final TicketRepository ticketRepository;
    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;
    private final VolunteerAssignmentRepository assignmentRepository;

    public CheckInService(TicketRepository ticketRepository,
                          CheckInRepository checkInRepository,
                          UserRepository userRepository,
                          VolunteerAssignmentRepository assignmentRepository) {
        this.ticketRepository = ticketRepository;
        this.checkInRepository = checkInRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public CheckInResponse validateTicket(String qrPayload, String staffEmail) {
        User staff = findStaff(staffEmail);
        Ticket ticket = ticketRepository.findByQrPayload(qrPayload)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ticket QR code"));

        authorizeStaffForTicket(staff, staffEmail, ticket);

        boolean alreadyCheckedIn = checkInRepository.existsByTicketId(ticket.getId());
        boolean valid = ticket.getStatus() == TicketStatus.ACTIVE && !alreadyCheckedIn;
        String message = valid
                ? "Ticket is valid for check-in"
                : "Ticket is not active or has already been checked in";

        return new CheckInResponse(
                valid,
                message,
                ticket.getTicketCode(),
                ticket.getBooking().getEvent().getTitle(),
                null
        );
    }

    @Transactional
    public CheckInResponse verifyTicket(String qrPayload, String staffEmail) {
        User staff = findStaff(staffEmail);
        Ticket ticket = ticketRepository.findByQrPayloadForUpdate(qrPayload)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ticket QR code"));

        authorizeStaffForTicket(staff, staffEmail, ticket);

        if (ticket.getBooking().getEvent().getStatus() == EventStatus.CANCELLED) {
            throw new IllegalStateException("Cannot check in tickets for a cancelled event");
        }

        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket is not active or has already been used");
        }

        if (checkInRepository.existsByTicketId(ticket.getId())) {
            throw new IllegalStateException("This ticket has already been checked in");
        }

        ticket.setStatus(TicketStatus.USED);

        CheckIn checkIn = new CheckIn();
        checkIn.setTicket(ticket);
        checkIn.setCheckedBy(staff);
        CheckIn saved = checkInRepository.save(checkIn);

        ticketRepository.save(ticket);

        return new CheckInResponse(
                true,
                "Check-in successful",
                ticket.getTicketCode(),
                ticket.getBooking().getEvent().getTitle(),
                saved.getCheckedInAt() == null
                        ? LocalDateTime.now() : saved.getCheckedInAt()
        );
    }

    private User findStaff(String staffEmail) {
        return userRepository.findByEmail(staffEmail)
                .orElseThrow(() -> new IllegalArgumentException("Staff account not found"));
    }

    private void authorizeStaffForTicket(User staff, String staffEmail, Ticket ticket) {
        Long eventId = ticket.getBooking().getEvent().getId();

        boolean isAdmin = staff.getRole() == Role.ADMIN;
        boolean isOrganiser = staff.getRole() == Role.ORGANISER
                && ticket.getBooking().getEvent().getOrganiser()
                .getEmail().equalsIgnoreCase(staffEmail);
        boolean isAssignedVolunteer = staff.getRole() == Role.VOLUNTEER
                && assignmentRepository.existsByEventIdAndVolunteerId(eventId, staff.getId());

        if (!isAdmin && !isOrganiser && !isAssignedVolunteer) {
            throw new AccessDeniedException(
                    "You are not authorized to check in attendees for this event");
        }
    }
}
