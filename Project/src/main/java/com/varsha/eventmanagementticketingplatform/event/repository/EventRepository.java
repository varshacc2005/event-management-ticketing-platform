package com.varsha.eventmanagementticketingplatform.event.repository;

import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.event.entity.EventStatus;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    Page<Event> findByStatus(EventStatus status, Pageable pageable);

    List<Event> findByOrganiser(User organiser);

    Page<Event> findByOrganiser(User organiser, Pageable pageable);

    List<Event> findByOrganiserAndStatus(User organiser, EventStatus status);
}
