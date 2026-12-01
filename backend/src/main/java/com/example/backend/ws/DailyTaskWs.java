package com.example.backend.ws;

import com.example.backend.dto.dailytask.DailyProgressResponse;
import com.example.backend.dto.dailytask.DailyTaskRequest;
import com.example.backend.dto.dailytask.DailyTaskResponse;
import com.example.backend.service.facade.DailyTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daily-tasks")
@RequiredArgsConstructor
@Tag(name = "Daily Tasks", description = "Daily to-do checklist and daily completion percentage heatmap")
public class DailyTaskWs {

    private final DailyTaskService dailyTaskService;

    @GetMapping
    @Operation(summary = "List daily to-do tasks for a specific date")
    public ResponseEntity<List<DailyTaskResponse>> findByDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(dailyTaskService.findByDate(targetDate));
    }

    @GetMapping("/progress")
    @Operation(summary = "Get daily completion percentages and color intensity levels for a date range")
    public ResponseEntity<List<DailyProgressResponse>> getProgress(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ResponseEntity.ok(dailyTaskService.getProgressSummary(start, end));
    }

    @PostMapping
    @Operation(summary = "Add a task to a day's to-do list")
    public ResponseEntity<DailyTaskResponse> create(@Valid @RequestBody DailyTaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dailyTaskService.create(request));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle completion state of a daily task")
    public ResponseEntity<DailyTaskResponse> toggleComplete(@PathVariable Long id) {
        return ResponseEntity.ok(dailyTaskService.toggleComplete(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a daily task")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dailyTaskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
