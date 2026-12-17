package com.training.day27;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Demonstrates RESTful controllers, DTOs, @PathVariable, @RequestParam, and content negotiation.
 */
@RestController
@RequestMapping("/api/catalog/events")
public class EventCatalogController {

    public record EventSummaryDto(Long id, String title, String city, double price) {}

    private static final List<EventSummaryDto> SAMPLE_EVENTS = List.of(
            new EventSummaryDto(1L, "Spring Boot Summit", "Bangalore", 999.0),
            new EventSummaryDto(2L, "Java Cloud Day", "Hyderabad", 499.0)
    );

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<EventSummaryDto>> searchEvents(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") double minPrice) {
        List<EventSummaryDto> filtered = SAMPLE_EVENTS.stream()
                .filter(e -> city == null || e.city().equalsIgnoreCase(city))
                .filter(e -> e.price() >= minPrice)
                .toList();
        return ResponseEntity.ok(filtered);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EventSummaryDto> getEventById(@PathVariable Long id) {
        return SAMPLE_EVENTS.stream()
                .filter(e -> e.id().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
