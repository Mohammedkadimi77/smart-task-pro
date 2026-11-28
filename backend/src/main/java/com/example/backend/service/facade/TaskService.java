package com.example.backend.service.facade;

import com.example.backend.dto.task.TaskRequest;
import com.example.backend.dto.task.TaskResponse;
import com.example.backend.enumtype.TaskStatus;

import java.util.List;

public interface TaskService {

    List<TaskResponse> findAllForCurrentUser(TaskStatus status, Long categoryId);

    TaskResponse findById(Long id);

    TaskResponse create(TaskRequest request);

    TaskResponse update(Long id, TaskRequest request);

    TaskResponse updateStatus(Long id, TaskStatus status);

    void delete(Long id);
}
