package com.varsha.eventmanagementticketingplatform.checkin.repository;

import com.varsha.eventmanagementticketingplatform.checkin.entity.VolunteerAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VolunteerAssignmentRepository
        extends JpaRepository<VolunteerAssignment, Long> {

    boolean existsByEventIdAndVolunteerId(Long eventId, Long volunteerId);

    List<VolunteerAssignment> findByVolunteerEmail(String email);

    List<VolunteerAssignment> findByEventId(Long eventId);
}
