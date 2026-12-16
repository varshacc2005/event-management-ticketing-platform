package com.varsha.eventmanagementticketingplatform.ticket.repository;

import com.varsha.eventmanagementticketingplatform.event.entity.Event;
import com.varsha.eventmanagementticketingplatform.ticket.entity.TicketCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {

    List<TicketCategory> findByEvent(Event event);

    boolean existsByEventAndNameIgnoreCase(Event event, String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM TicketCategory c WHERE c.id = :id")
    Optional<TicketCategory> findByIdForUpdate(@Param("id") Long id);
}