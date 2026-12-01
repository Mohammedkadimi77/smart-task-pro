package com.example.backend.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime eventDate;
    private long remainingSeconds;
    private Long eventCategoryId;
    private String eventCategoryName;
    private String eventCategoryColor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
