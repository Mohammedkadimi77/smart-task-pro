package com.example.backend.dto.dailytask;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyProgressResponse {

    private LocalDate date;
    private long totalTasks;
    private long completedTasks;
    private int completionPercentage;
    private int level;
}
