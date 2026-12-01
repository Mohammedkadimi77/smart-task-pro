package com.example.backend.service.facade;

import com.example.backend.dto.dailytask.DailyProgressResponse;
import com.example.backend.dto.dailytask.DailyTaskRequest;
import com.example.backend.dto.dailytask.DailyTaskResponse;

import java.time.LocalDate;
import java.util.List;

public interface DailyTaskService {

    List<DailyTaskResponse> findByDate(LocalDate date);

    List<DailyProgressResponse> getProgressSummary(LocalDate startDate, LocalDate endDate);

    DailyTaskResponse create(DailyTaskRequest request);

    DailyTaskResponse toggleComplete(Long id);

    void delete(Long id);
}
