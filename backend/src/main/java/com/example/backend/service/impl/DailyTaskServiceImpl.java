package com.example.backend.service.impl;

import com.example.backend.dao.DailyTaskDao;
import com.example.backend.dto.dailytask.DailyProgressResponse;
import com.example.backend.dto.dailytask.DailyTaskRequest;
import com.example.backend.dto.dailytask.DailyTaskResponse;
import com.example.backend.entity.DailyTask;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.DailyTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DailyTaskServiceImpl implements DailyTaskService {

    private final DailyTaskDao dailyTaskDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<DailyTaskResponse> findByDate(LocalDate date) {
        User currentUser = authService.getCurrentUser();
        return dailyTaskDao.findByUserIdAndTaskDateOrderByCreatedAtAsc(currentUser.getId(), date)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyProgressResponse> getProgressSummary(LocalDate startDate, LocalDate endDate) {
        User currentUser = authService.getCurrentUser();
        List<DailyTask> tasks = dailyTaskDao.findByUserIdAndTaskDateBetweenOrderByTaskDateAscCreatedAtAsc(
                currentUser.getId(),
                startDate,
                endDate
        );

        Map<LocalDate, List<DailyTask>> grouped = tasks.stream()
                .collect(Collectors.groupingBy(DailyTask::getTaskDate, TreeMap::new, Collectors.toList()));

        return grouped.entrySet().stream()
                .map(entry -> buildProgress(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Override
    @Transactional
    public DailyTaskResponse create(DailyTaskRequest request) {
        User currentUser = authService.getCurrentUser();
        DailyTask task = DailyTask.builder()
                .title(request.getTitle().trim())
                .taskDate(request.getTaskDate())
                .completed(Boolean.TRUE.equals(request.getCompleted()))
                .user(currentUser)
                .build();
        return toResponse(dailyTaskDao.save(task));
    }

    @Override
    @Transactional
    public DailyTaskResponse toggleComplete(Long id) {
        DailyTask task = getOwnedDailyTask(id);
        task.setCompleted(!task.isCompleted());
        return toResponse(dailyTaskDao.save(task));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        DailyTask task = getOwnedDailyTask(id);
        dailyTaskDao.delete(task);
    }

    private DailyTask getOwnedDailyTask(Long id) {
        User currentUser = authService.getCurrentUser();
        return dailyTaskDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("DailyTask", "id", id));
    }

    private DailyProgressResponse buildProgress(LocalDate date, List<DailyTask> tasks) {
        long total = tasks.size();
        long completed = tasks.stream().filter(DailyTask::isCompleted).count();
        int percentage = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
        int level = computeColorLevel(completed, percentage);

        return DailyProgressResponse.builder()
                .date(date)
                .totalTasks(total)
                .completedTasks(completed)
                .completionPercentage(percentage)
                .level(level)
                .build();
    }

    private int computeColorLevel(long completed, int percentage) {
        if (completed == 0 || percentage == 0) {
            return 0;
        }
        if (percentage <= 25) {
            return 1;
        }
        if (percentage <= 50) {
            return 2;
        }
        if (percentage <= 75) {
            return 3;
        }
        if (percentage < 100) {
            return 4;
        }
        return 5;
    }

    private DailyTaskResponse toResponse(DailyTask task) {
        return DailyTaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .taskDate(task.getTaskDate())
                .completed(task.isCompleted())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
