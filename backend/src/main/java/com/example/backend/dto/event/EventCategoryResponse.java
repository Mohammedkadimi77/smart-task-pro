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
public class EventCategoryResponse {

    private Long id;
    private String name;
    private String color;
    private String description;
    private int eventCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
