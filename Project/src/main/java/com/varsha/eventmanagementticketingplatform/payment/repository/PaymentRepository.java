package com.varsha.eventmanagementticketingplatform.payment.repository;

import com.varsha.eventmanagementticketingplatform.payment.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByTransactionReference(String transactionReference);

    Page<Payment> findByBookingAttendeeEmailOrderByCreatedAtDesc(String email, Pageable pageable);
}
