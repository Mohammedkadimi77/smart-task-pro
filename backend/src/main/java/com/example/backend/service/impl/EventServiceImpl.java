package com.example.backend.service.impl;

import com.example.backend.dao.EventCategoryDao;
import com.example.backend.dao.EventDao;
import com.example.backend.dto.event.EventRequest;
import com.example.backend.dto.event.EventResponse;
import com.example.backend.entity.Event;
import com.example.backend.entity.EventCategory;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventDao eventDao;
    private final EventCategoryDao eventCategoryDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<EventResponse> findAllForCurrentUser(Long eventCategoryId, boolean upcomingOnly) {
        User currentUser = authService.getCurrentUser();
        List<Event> events;
        if (eventCategoryId != null) {
            events = eventDao.findByUserIdAndEventCategoryIdOrderByEventDateAsc(
                    currentUser.getId(),
                    eventCategoryId
            );
            if (upcomingOnly) {
                LocalDateTime now = LocalDateTime.now();
                events = events.stream()
                        .filter(e -> e.getEventDate().isAfter(now))
                        .toList();
            }
        } else if (upcomingOnly) {
            events = eventDao.findByUserIdAndEventDateAfterOrderByEventDateAsc(
                    currentUser.getId(),
                    LocalDateTime.now()
            );
        } else {
            events = eventDao.findByUserIdOrderByEventDateAsc(currentUser.getId());
        }
        return events.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return toResponse(getOwnedEvent(id));
    }

    @Override
    @Transactional
    public EventResponse create(EventRequest request) {
        User currentUser = authService.getCurrentUser();
        EventCategory category = resolveCategory(request.getEventCategoryId(), currentUser.getId());

        Event event = Event.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .location(request.getLocation())
                .eventDate(request.getEventDate())
                .user(currentUser)
                .eventCategory(category)
                .build();

        return toResponse(eventDao.save(event));
    }

    @Override
    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = getOwnedEvent(id);
        EventCategory category = resolveCategory(request.getEventCategoryId(), event.getUser().getId());

        event.setTitle(request.getTitle().trim());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setEventDate(request.getEventDate());
        event.setEventCategory(category);

        return toResponse(eventDao.save(event));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Event event = getOwnedEvent(id);
        eventDao.delete(event);
    }

    private Event getOwnedEvent(Long id) {
        User currentUser = authService.getCurrentUser();
        return eventDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
    }

    private EventCategory resolveCategory(Long categoryId, Long userId) {
        if (categoryId == null) {
            return null;
        }
        return eventCategoryDao.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("EventCategory", "id", categoryId));
    }

    private EventResponse toResponse(Event event) {
        EventCategory category = event.getEventCategory();
        long remainingSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), event.getEventDate());

        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .remainingSeconds(remainingSeconds)
                .eventCategoryId(category != null ? category.getId() : null)
                .eventCategoryName(category != null ? category.getName() : null)
                .eventCategoryColor(category != null ? category.getColor() : null)
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }
}
