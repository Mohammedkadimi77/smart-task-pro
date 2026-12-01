package com.example.backend.ws;

import com.example.backend.dto.event.EventRequest;
import com.example.backend.dto.event.EventResponse;
import com.example.backend.service.facade.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Manage upcoming events and deadlines (independent from tasks)")
public class EventWs {

    private final EventService eventService;

    @GetMapping
    @Operation(summary = "List events for current user ordered by event date")
    public ResponseEntity<List<EventResponse>> findAll(
            @RequestParam(required = false) Long eventCategoryId,
            @RequestParam(defaultValue = "false") boolean upcomingOnly
    ) {
        return ResponseEntity.ok(eventService.findAllForCurrentUser(eventCategoryId, upcomingOnly));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID")
    public ResponseEntity<EventResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new upcoming event")
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an upcoming event")
    public ResponseEntity<EventResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request
    ) {
        return ResponseEntity.ok(eventService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an upcoming event")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
