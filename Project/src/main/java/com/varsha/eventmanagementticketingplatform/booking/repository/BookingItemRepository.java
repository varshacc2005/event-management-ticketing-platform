package com.varsha.eventmanagementticketingplatform.booking.repository;

import com.varsha.eventmanagementticketingplatform.booking.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    List<BookingItem> findByBookingId(Long bookingId);
}