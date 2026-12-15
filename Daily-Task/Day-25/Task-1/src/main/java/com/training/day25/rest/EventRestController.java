package com.training.day25.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Demonstrates REST design principles:
 * - Plural noun resource naming (/api/events)
 * - HTTP method semantics (GET, POST, PUT, PATCH, DELETE)
 * - Appropriate 2xx / 4xx status codes
 * - Idempotency (GET, PUT, DELETE) and statelessness
 */
@RestController
@RequestMapping("/api/events")
public class EventRestController {

    private final Map<Long, EventDto> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public record EventDto(Long id, String name, Integer capacity) {}

    @GetMapping
    public ResponseEntity<Collection<EventDto>> getAllEvents() {
        return ResponseEntity.ok(store.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        EventDto event = store.get(id);
        return event != null
                ? ResponseEntity.ok(event)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@RequestBody EventDto request) {
        if (request.name() == null || request.name().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        long id = idGenerator.getAndIncrement();
        EventDto created = new EventDto(id, request.name(), request.capacity());
        store.put(id, created);
        return ResponseEntity.created(URI.create("/api/events/" + id)).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDto> replaceEvent(@PathVariable Long id, @RequestBody EventDto request) {
        if (request.name() == null || request.name().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        EventDto updated = new EventDto(id, request.name(), request.capacity());
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EventDto> patchEvent(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        EventDto existing = store.get(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        String name = updates.containsKey("name") ? String.valueOf(updates.get("name")) : existing.name();
        Integer capacity = updates.containsKey("capacity")
                ? ((Number) updates.get("capacity")).intValue()
                : existing.capacity();
        EventDto patched = new EventDto(id, name, capacity);
        store.put(id, patched);
        return ResponseEntity.ok(patched);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        store.remove(id);
        return ResponseEntity.noContent().build();
    }
}
