package com.example.backend.service.facade;

import com.example.backend.dto.task.TaskNoteDto;

import java.util.List;

public interface TaskNoteService {

    List<TaskNoteDto> findByTaskId(Long taskId);

    TaskNoteDto create(Long taskId, TaskNoteDto request);

    TaskNoteDto update(Long id, TaskNoteDto request);

    void delete(Long id);
}
