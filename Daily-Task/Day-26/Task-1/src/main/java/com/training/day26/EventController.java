package com.training.day26;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Events", description = "Event management endpoints with validation and OpenAPI docs")
public class EventController {

    private final Map<Long, EventRequest> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @PostMapping
    @Operation(summary = "Create a new event", description = "Validates request body and returns 201 Created")
    @ApiResponse(responseCode = "201", description = "Event created")
    @ApiResponse(responseCode = "400", description = "Validation failed (ProblemDetail)")
    public ResponseEntity<Map<String, Object>> createEvent(@Valid @RequestBody EventRequest request) {
        long id = idGenerator.getAndIncrement();
        store.put(id, request);
        return ResponseEntity.created(URI.create("/api/events/" + id))
                .body(Map.of("id", id, "event", request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID", description = "Returns 404 ProblemDetail if not found")
    @ApiResponse(responseCode = "200", description = "Event found")
    @ApiResponse(responseCode = "404", description = "Event not found (ProblemDetail)")
    public ResponseEntity<EventRequest> getEvent(@PathVariable Long id) {
        EventRequest event = store.get(id);
        if (event == null) {
            throw new EventNotFoundException(id);
        }
        return ResponseEntity.ok(event);
    }
}
