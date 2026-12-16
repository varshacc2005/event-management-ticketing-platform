package com.varsha.eventmanagementticketingplatform.booking.repository;

import com.varsha.eventmanagementticketingplatform.booking.entity.Booking;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByAttendeeOrderByCreatedAtDesc(User attendee);

    Page<Booking> findByAttendeeOrderByCreatedAtDesc(User attendee, Pageable pageable);

    boolean existsByAttendeeIdAndEventIdAndStatus(Long attendeeId, Long eventId, BookingStatus status);

    List<Booking> findByEventIdIn(List<Long> eventIds);

    Optional<Booking> findByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @Query("""
           SELECT b.event.id, COUNT(b), COALESCE(SUM(b.totalAmount), 0)
           FROM Booking b
           WHERE b.event.organiser.id = :organiserId AND b.status = :status
           GROUP BY b.event.id
           HAVING COUNT(b) > 0
           """)
    List<Object[]> findBookingAggregatesByOrganiserAndStatus(
            @Param("organiserId") Long organiserId,
            @Param("status") BookingStatus status);
}
