package com.example.backend.ws;

import com.example.backend.dto.event.EventCategoryRequest;
import com.example.backend.dto.event.EventCategoryResponse;
import com.example.backend.service.facade.EventCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/event-categories")
@RequiredArgsConstructor
@Tag(name = "Event Categories", description = "Manage standalone event categories (independent from tasks)")
public class EventCategoryWs {

    private final EventCategoryService eventCategoryService;

    @GetMapping
    @Operation(summary = "List all event categories for current user")
    public ResponseEntity<List<EventCategoryResponse>> findAll() {
        return ResponseEntity.ok(eventCategoryService.findAllForCurrentUser());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event category by ID")
    public ResponseEntity<EventCategoryResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(eventCategoryService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new event category")
    public ResponseEntity<EventCategoryResponse> create(@Valid @RequestBody EventCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventCategoryService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an event category")
    public ResponseEntity<EventCategoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody EventCategoryRequest request
    ) {
        return ResponseEntity.ok(eventCategoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an event category")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventCategoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
