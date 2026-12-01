package com.example.backend.service.facade;

import com.example.backend.dto.event.EventRequest;
import com.example.backend.dto.event.EventResponse;

import java.util.List;

public interface EventService {

    List<EventResponse> findAllForCurrentUser(Long eventCategoryId, boolean upcomingOnly);

    EventResponse findById(Long id);

    EventResponse create(EventRequest request);

    EventResponse update(Long id, EventRequest request);

    void delete(Long id);
}
