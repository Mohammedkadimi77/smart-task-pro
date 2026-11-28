package com.example.backend.dao;

import com.example.backend.entity.Task;
import com.example.backend.enumtype.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TaskDao extends JpaRepository<Task, Long> {

    List<Task> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Task> findByUserIdAndStatusOrderByDueDateAsc(Long userId, TaskStatus status);

    List<Task> findByUserIdAndCategoryIdOrderByCreatedAtDesc(Long userId, Long categoryId);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    List<Task> findByStatusNotInAndDueDateBetweenAndReminderSentFalse(
            Collection<TaskStatus> excludedStatuses,
            LocalDateTime start,
            LocalDateTime end
    );

    List<Task> findByStatusNotInAndDueDateBeforeAndOverdueNotifiedFalse(
            Collection<TaskStatus> excludedStatuses,
            LocalDateTime now
    );
}
