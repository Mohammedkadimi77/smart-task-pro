package com.example.backend.service.facade;

import com.example.backend.dto.notification.NotificationResponse;
import com.example.backend.entity.Task;
import com.example.backend.entity.User;
import com.example.backend.enumtype.NotificationType;

import java.util.List;

public interface NotificationService {

    List<NotificationResponse> findAllForCurrentUser(boolean unreadOnly);

    long countUnreadForCurrentUser();

    NotificationResponse markAsRead(Long id);

    void markAllAsRead();

    void delete(Long id);

    NotificationResponse createNotification(User user, Task task, String title, String message, NotificationType type);
}
