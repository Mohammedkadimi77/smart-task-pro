package com.example.backend.service.impl;

import com.example.backend.dao.CategoryDao;
import com.example.backend.dao.TaskDao;
import com.example.backend.dto.task.SubtaskDto;
import com.example.backend.dto.task.TaskNoteDto;
import com.example.backend.dto.task.TaskRequest;
import com.example.backend.dto.task.TaskResponse;
import com.example.backend.entity.Category;
import com.example.backend.entity.Subtask;
import com.example.backend.entity.Task;
import com.example.backend.entity.TaskNote;
import com.example.backend.entity.User;
import com.example.backend.enumtype.NotificationType;
import com.example.backend.enumtype.TaskPriority;
import com.example.backend.enumtype.TaskStatus;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.NotificationService;
import com.example.backend.service.facade.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskDao taskDao;
    private final CategoryDao categoryDao;
    private final AuthService authService;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> findAllForCurrentUser(TaskStatus status, Long categoryId) {
        User currentUser = authService.getCurrentUser();
        List<Task> tasks;
        if (status != null) {
            tasks = taskDao.findByUserIdAndStatusOrderByDueDateAsc(currentUser.getId(), status);
        } else if (categoryId != null) {
            tasks = taskDao.findByUserIdAndCategoryIdOrderByCreatedAtDesc(currentUser.getId(), categoryId);
        } else {
            tasks = taskDao.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        }
        return tasks.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse findById(Long id) {
        return toResponse(getOwnedTask(id));
    }

    @Override
    @Transactional
    public TaskResponse create(TaskRequest request) {
        User currentUser = authService.getCurrentUser();
        Category category = resolveCategory(request.getCategoryId(), currentUser.getId());

        TaskStatus status = request.getStatus() != null ? request.getStatus() : TaskStatus.TODO;
        TaskPriority priority = request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM;

        Task task = Task.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .status(status)
                .priority(priority)
                .dueDate(request.getDueDate())
                .completedAt(status == TaskStatus.DONE ? LocalDateTime.now() : null)
                .user(currentUser)
                .category(category)
                .build();

        return toResponse(taskDao.save(task));
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = getOwnedTask(id);
        TaskStatus previousStatus = task.getStatus();

        Category category = resolveCategory(request.getCategoryId(), task.getUser().getId());

        if (!Objects.equals(task.getDueDate(), request.getDueDate())) {
            task.setReminderSent(false);
            task.setOverdueNotified(false);
        }

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            applyStatusChange(task, request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        task.setDueDate(request.getDueDate());
        task.setCategory(category);

        Task saved = taskDao.save(task);
        notifyIfNewlyCompleted(saved, previousStatus);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus status) {
        Task task = getOwnedTask(id);
        TaskStatus previousStatus = task.getStatus();
        applyStatusChange(task, status);
        Task saved = taskDao.save(task);
        notifyIfNewlyCompleted(saved, previousStatus);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = getOwnedTask(id);
        taskDao.delete(task);
    }

    private Task getOwnedTask(Long id) {
        User currentUser = authService.getCurrentUser();
        return taskDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
    }

    private Category resolveCategory(Long categoryId, Long userId) {
        if (categoryId == null) {
            return null;
        }
        return categoryDao.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
    }

    private void applyStatusChange(Task task, TaskStatus newStatus) {
        task.setStatus(newStatus);
        if (newStatus == TaskStatus.DONE) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }
        } else {
            task.setCompletedAt(null);
        }
    }

    private void notifyIfNewlyCompleted(Task task, TaskStatus previousStatus) {
        if (previousStatus != TaskStatus.DONE && task.getStatus() == TaskStatus.DONE) {
            notificationService.createNotification(
                    task.getUser(),
                    task,
                    "Task completed",
                    "You completed the task: " + task.getTitle(),
                    NotificationType.TASK_COMPLETED
            );
        }
    }

    private TaskResponse toResponse(Task task) {
        Category category = task.getCategory();
        List<SubtaskDto> subtaskDtos = task.getSubtasks().stream()
                .map(this::toSubtaskDto)
                .toList();
        List<TaskNoteDto> noteDtos = task.getNotes().stream()
                .map(this::toNoteDto)
                .toList();

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .completedAt(task.getCompletedAt())
                .categoryId(category != null ? category.getId() : null)
                .categoryName(category != null ? category.getName() : null)
                .categoryColor(category != null ? category.getColor() : null)
                .subtasks(subtaskDtos)
                .notes(noteDtos)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    private SubtaskDto toSubtaskDto(Subtask subtask) {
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

    private TaskNoteDto toNoteDto(TaskNote note) {
        return TaskNoteDto.builder()
                .id(note.getId())
                .content(note.getContent())
                .taskId(note.getTask().getId())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
