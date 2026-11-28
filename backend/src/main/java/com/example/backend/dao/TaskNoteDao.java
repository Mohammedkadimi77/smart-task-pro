package com.example.backend.dao;

import com.example.backend.entity.TaskNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskNoteDao extends JpaRepository<TaskNote, Long> {

    List<TaskNote> findByTaskIdOrderByCreatedAtDesc(Long taskId);

    Optional<TaskNote> findByIdAndTaskUserId(Long id, Long userId);
}
