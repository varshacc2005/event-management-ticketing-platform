package com.varsha.eventmanagementticketingplatform.feedback.repository;

import com.varsha.eventmanagementticketingplatform.feedback.entity.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsByEventIdAndAttendeeId(Long eventId, Long attendeeId);

    List<Feedback> findByEventIdOrderByCreatedAtDesc(Long eventId);

    Page<Feedback> findByEventIdOrderByCreatedAtDesc(Long eventId, Pageable pageable);

    List<Feedback> findByEventIdIn(List<Long> eventIds);
}
