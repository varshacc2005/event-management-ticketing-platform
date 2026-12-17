package com.training.day28;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventTransactionalService {

    private final EventJpaRepository repository;

    public EventTransactionalService(EventJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<Object> getPublishedEvents(int page, int size) {
        return repository.findByStatus(
                "PUBLISHED",
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "startDate")));
    }
}
