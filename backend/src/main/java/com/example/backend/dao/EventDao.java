package com.example.backend.dao;

import com.example.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventDao extends JpaRepository<Event, Long> {

    List<Event> findByUserIdOrderByEventDateAsc(Long userId);

    List<Event> findByUserIdAndEventCategoryIdOrderByEventDateAsc(Long userId, Long eventCategoryId);

    List<Event> findByUserIdAndEventDateAfterOrderByEventDateAsc(Long userId, LocalDateTime now);

    Optional<Event> findByIdAndUserId(Long id, Long userId);
}
