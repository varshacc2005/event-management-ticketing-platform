package com.training.day28;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventJpaRepository extends JpaRepository<Object, Long> {
    Page<Object> findByStatus(String status, Pageable pageable);
    Page<Object> findByOrganiserId(Long organiserId, Pageable pageable);
}
