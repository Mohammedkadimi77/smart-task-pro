package com.example.backend.ws;

import com.example.backend.dto.task.SubtaskDto;
import com.example.backend.service.facade.SubtaskService;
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
@Tag(name = "Subtasks", description = "Manage subtasks within a task")
public class SubtaskWs {

    private final SubtaskService subtaskService;

    @GetMapping("/tasks/{taskId}/subtasks")
    @Operation(summary = "List subtasks for a task")
    public ResponseEntity<List<SubtaskDto>> findByTaskId(@PathVariable Long taskId) {
        return ResponseEntity.ok(subtaskService.findByTaskId(taskId));
    }

    @PostMapping("/tasks/{taskId}/subtasks")
    @Operation(summary = "Add a subtask to a task")
    public ResponseEntity<SubtaskDto> create(
            @PathVariable Long taskId,
            @Valid @RequestBody SubtaskDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subtaskService.create(taskId, request));
    }

    @PutMapping("/subtasks/{id}")
    @Operation(summary = "Update a subtask")
    public ResponseEntity<SubtaskDto> update(
            @PathVariable Long id,
            @Valid @RequestBody SubtaskDto request
    ) {
        return ResponseEntity.ok(subtaskService.update(id, request));
    }

    @PatchMapping("/subtasks/{id}/toggle")
    @Operation(summary = "Toggle subtask completion state")
    public ResponseEntity<SubtaskDto> toggleComplete(@PathVariable Long id) {
        return ResponseEntity.ok(subtaskService.toggleComplete(id));
    }

    @DeleteMapping("/subtasks/{id}")
    @Operation(summary = "Delete a subtask")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        subtaskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
