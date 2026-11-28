package com.example.backend.dto.task;

import com.example.backend.enumtype.TaskPriority;
import com.example.backend.enumtype.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private List<SubtaskDto> subtasks;
    private List<TaskNoteDto> notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
