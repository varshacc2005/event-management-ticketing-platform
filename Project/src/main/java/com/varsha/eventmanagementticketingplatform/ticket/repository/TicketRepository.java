package com.varsha.eventmanagementticketingplatform.ticket.repository;

import com.varsha.eventmanagementticketingplatform.ticket.entity.Ticket;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByBookingAttendeeEmailOrderByIssuedAtDesc(String email);

    Page<Ticket> findByBookingAttendeeEmailOrderByIssuedAtDesc(String email, Pageable pageable);

    Optional<Ticket> findByTicketCode(String ticketCode);

    Optional<Ticket> findByQrPayload(String qrPayload);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.qrPayload = :qrPayload")
    Optional<Ticket> findByQrPayloadForUpdate(@Param("qrPayload") String qrPayload);
}
