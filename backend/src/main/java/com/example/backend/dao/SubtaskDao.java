package com.example.backend.dao;

import com.example.backend.entity.Subtask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubtaskDao extends JpaRepository<Subtask, Long> {

    List<Subtask> findByTaskIdOrderByDisplayOrderAscIdAsc(Long taskId);

    Optional<Subtask> findByIdAndTaskUserId(Long id, Long userId);
}
