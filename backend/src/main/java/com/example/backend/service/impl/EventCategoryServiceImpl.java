package com.example.backend.service.impl;

import com.example.backend.dao.EventCategoryDao;
import com.example.backend.dao.EventDao;
import com.example.backend.dto.event.EventCategoryRequest;
import com.example.backend.dto.event.EventCategoryResponse;
import com.example.backend.entity.Event;
import com.example.backend.entity.EventCategory;
import com.example.backend.entity.User;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.EventCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventCategoryServiceImpl implements EventCategoryService {

    private final EventCategoryDao eventCategoryDao;
    private final EventDao eventDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<EventCategoryResponse> findAllForCurrentUser() {
        User currentUser = authService.getCurrentUser();
        return eventCategoryDao.findByUserIdOrderByNameAsc(currentUser.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EventCategoryResponse findById(Long id) {
        return toResponse(getOwnedCategory(id));
    }

    @Override
    @Transactional
    public EventCategoryResponse create(EventCategoryRequest request) {
        User currentUser = authService.getCurrentUser();
        String trimmedName = request.getName().trim();
        if (eventCategoryDao.existsByNameIgnoreCaseAndUserId(trimmedName, currentUser.getId())) {
            throw new BusinessException("Event category with this name already exists", HttpStatus.CONFLICT);
        }

        EventCategory category = EventCategory.builder()
                .name(trimmedName)
                .color(request.getColor())
                .description(request.getDescription())
                .user(currentUser)
                .build();

        return toResponse(eventCategoryDao.save(category));
    }

    @Override
    @Transactional
    public EventCategoryResponse update(Long id, EventCategoryRequest request) {
        EventCategory category = getOwnedCategory(id);
        String trimmedName = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(trimmedName)
                && eventCategoryDao.existsByNameIgnoreCaseAndUserId(trimmedName, category.getUser().getId())) {
            throw new BusinessException("Event category with this name already exists", HttpStatus.CONFLICT);
        }

        category.setName(trimmedName);
        category.setColor(request.getColor());
        category.setDescription(request.getDescription());
        return toResponse(eventCategoryDao.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        EventCategory category = getOwnedCategory(id);
        List<Event> linkedEvents = eventDao.findByUserIdAndEventCategoryIdOrderByEventDateAsc(
                category.getUser().getId(),
                category.getId()
        );
        for (Event event : linkedEvents) {
            event.setEventCategory(null);
        }
        eventDao.saveAll(linkedEvents);
        eventCategoryDao.delete(category);
    }

    private EventCategory getOwnedCategory(Long id) {
        User currentUser = authService.getCurrentUser();
        return eventCategoryDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory", "id", id));
    }

    private EventCategoryResponse toResponse(EventCategory category) {
        int eventCount = category.getEvents() != null ? category.getEvents().size() : 0;
        return EventCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .description(category.getDescription())
                .eventCount(eventCount)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
