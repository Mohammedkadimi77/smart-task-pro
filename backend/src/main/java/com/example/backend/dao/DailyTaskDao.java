package com.example.backend.dao;

import com.example.backend.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyTaskDao extends JpaRepository<DailyTask, Long> {

    List<DailyTask> findByUserIdAndTaskDateOrderByCreatedAtAsc(Long userId, LocalDate taskDate);

    List<DailyTask> findByUserIdAndTaskDateBetweenOrderByTaskDateAscCreatedAtAsc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    Optional<DailyTask> findByIdAndUserId(Long id, Long userId);
}
