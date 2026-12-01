package com.example.backend.dao;

import com.example.backend.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventCategoryDao extends JpaRepository<EventCategory, Long> {

    List<EventCategory> findByUserIdOrderByNameAsc(Long userId);

    Optional<EventCategory> findByIdAndUserId(Long id, Long userId);

    boolean existsByNameIgnoreCaseAndUserId(String name, Long userId);
}
