package com.example.backend.service.facade;

import com.example.backend.dto.event.EventCategoryRequest;
import com.example.backend.dto.event.EventCategoryResponse;

import java.util.List;

public interface EventCategoryService {

    List<EventCategoryResponse> findAllForCurrentUser();

    EventCategoryResponse findById(Long id);

    EventCategoryResponse create(EventCategoryRequest request);

    EventCategoryResponse update(Long id, EventCategoryRequest request);

    void delete(Long id);
}
