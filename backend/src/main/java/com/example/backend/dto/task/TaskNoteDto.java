package com.example.backend.dto.task;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskNoteDto {

    private Long id;

    @NotBlank(message = "Note content is required")
    private String content;

    private Long taskId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
