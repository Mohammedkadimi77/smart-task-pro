package com.example.backend.service.facade;

import com.example.backend.dto.task.SubtaskDto;

import java.util.List;

public interface SubtaskService {

    List<SubtaskDto> findByTaskId(Long taskId);

    SubtaskDto create(Long taskId, SubtaskDto request);

    SubtaskDto update(Long id, SubtaskDto request);

    SubtaskDto toggleComplete(Long id);

    void delete(Long id);
}
