package com.example.backend.ws;

import com.example.backend.dto.task.TaskNoteDto;
import com.example.backend.service.facade.TaskNoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Task Notes", description = "Manage notes attached to a task")
public class TaskNoteWs {

    private final TaskNoteService taskNoteService;

    @GetMapping("/tasks/{taskId}/notes")
    @Operation(summary = "List notes for a task")
    public ResponseEntity<List<TaskNoteDto>> findByTaskId(@PathVariable Long taskId) {
        return ResponseEntity.ok(taskNoteService.findByTaskId(taskId));
    }

    @PostMapping("/tasks/{taskId}/notes")
    @Operation(summary = "Add a note to a task")
    public ResponseEntity<TaskNoteDto> create(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskNoteDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskNoteService.create(taskId, request));
    }

    @PutMapping("/notes/{id}")
    @Operation(summary = "Update a task note")
    public ResponseEntity<TaskNoteDto> update(
            @PathVariable Long id,
            @Valid @RequestBody TaskNoteDto request
    ) {
        return ResponseEntity.ok(taskNoteService.update(id, request));
    }

    @DeleteMapping("/notes/{id}")
    @Operation(summary = "Delete a task note")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskNoteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
