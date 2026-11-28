package com.example.backend.service.impl;

import com.example.backend.dao.TaskDao;
import com.example.backend.dao.TaskNoteDao;
import com.example.backend.dto.task.TaskNoteDto;
import com.example.backend.entity.Task;
import com.example.backend.entity.TaskNote;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.TaskNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskNoteServiceImpl implements TaskNoteService {

    private final TaskNoteDao taskNoteDao;
    private final TaskDao taskDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<TaskNoteDto> findByTaskId(Long taskId) {
        Task task = getOwnedTask(taskId);
        return taskNoteDao.findByTaskIdOrderByCreatedAtDesc(task.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public TaskNoteDto create(Long taskId, TaskNoteDto request) {
        Task task = getOwnedTask(taskId);
        TaskNote note = TaskNote.builder()
                .content(request.getContent().trim())
                .task(task)
                .build();
        return toDto(taskNoteDao.save(note));
    }

    @Override
    @Transactional
    public TaskNoteDto update(Long id, TaskNoteDto request) {
        TaskNote note = getOwnedNote(id);
        note.setContent(request.getContent().trim());
        return toDto(taskNoteDao.save(note));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TaskNote note = getOwnedNote(id);
        taskNoteDao.delete(note);
    }

    private Task getOwnedTask(Long taskId) {
        User currentUser = authService.getCurrentUser();
        return taskDao.findByIdAndUserId(taskId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
    }

    private TaskNote getOwnedNote(Long id) {
        User currentUser = authService.getCurrentUser();
        return taskNoteDao.findByIdAndTaskUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("TaskNote", "id", id));
    }

    private TaskNoteDto toDto(TaskNote note) {
        return TaskNoteDto.builder()
                .id(note.getId())
                .content(note.getContent())
                .taskId(note.getTask().getId())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
