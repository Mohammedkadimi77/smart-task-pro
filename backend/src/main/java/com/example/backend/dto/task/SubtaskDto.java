package com.example.backend.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubtaskDto {

    private Long id;

    @NotBlank(message = "Subtask title is required")
    @Size(max = 200, message = "Subtask title must not exceed 200 characters")
    private String title;

    private boolean completed;
    private Integer displayOrder;
    private Long taskId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
