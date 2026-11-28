package com.example.backend.service.impl;

import com.example.backend.dao.SubtaskDao;
import com.example.backend.dao.TaskDao;
import com.example.backend.dto.task.SubtaskDto;
import com.example.backend.entity.Subtask;
import com.example.backend.entity.Task;
import com.example.backend.entity.User;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.SubtaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubtaskServiceImpl implements SubtaskService {

    private final SubtaskDao subtaskDao;
    private final TaskDao taskDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<SubtaskDto> findByTaskId(Long taskId) {
        Task task = getOwnedTask(taskId);
        return subtaskDao.findByTaskIdOrderByDisplayOrderAscIdAsc(task.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public SubtaskDto create(Long taskId, SubtaskDto request) {
        Task task = getOwnedTask(taskId);
        Subtask subtask = Subtask.builder()
                .title(request.getTitle().trim())
                .completed(request.isCompleted())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .task(task)
                .build();
        return toDto(subtaskDao.save(subtask));
    }

    @Override
    @Transactional
    public SubtaskDto update(Long id, SubtaskDto request) {
        Subtask subtask = getOwnedSubtask(id);
        subtask.setTitle(request.getTitle().trim());
        subtask.setCompleted(request.isCompleted());
        if (request.getDisplayOrder() != null) {
            subtask.setDisplayOrder(request.getDisplayOrder());
        }
        return toDto(subtaskDao.save(subtask));
    }

    @Override
    @Transactional
    public SubtaskDto toggleComplete(Long id) {
        Subtask subtask = getOwnedSubtask(id);
        subtask.setCompleted(!subtask.isCompleted());
        return toDto(subtaskDao.save(subtask));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Subtask subtask = getOwnedSubtask(id);
        subtaskDao.delete(subtask);
    }

    private Task getOwnedTask(Long taskId) {
        User currentUser = authService.getCurrentUser();
        return taskDao.findByIdAndUserId(taskId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
    }

    private Subtask getOwnedSubtask(Long id) {
        User currentUser = authService.getCurrentUser();
        return subtaskDao.findByIdAndTaskUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", id));
    }

    private SubtaskDto toDto(Subtask subtask) {
        return SubtaskDto.builder()
                .id(subtask.getId())
                .title(subtask.getTitle())
                .completed(subtask.isCompleted())
                .displayOrder(subtask.getDisplayOrder())
                .taskId(subtask.getTask().getId())
                .createdAt(subtask.getCreatedAt())
                .updatedAt(subtask.getUpdatedAt())
                .build();
    }
}
