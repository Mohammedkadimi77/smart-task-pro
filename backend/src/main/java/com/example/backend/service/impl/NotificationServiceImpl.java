package com.example.backend.service.impl;

import com.example.backend.dao.NotificationDao;
import com.example.backend.dto.notification.NotificationResponse;
import com.example.backend.entity.Notification;
import com.example.backend.entity.Task;
import com.example.backend.entity.User;
import com.example.backend.enumtype.NotificationType;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDao notificationDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> findAllForCurrentUser(boolean unreadOnly) {
        User currentUser = authService.getCurrentUser();
        List<Notification> notifications = unreadOnly
                ? notificationDao.findByUserIdAndReadFalseOrderByCreatedAtDesc(currentUser.getId())
                : notificationDao.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        return notifications.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadForCurrentUser() {
        User currentUser = authService.getCurrentUser();
        return notificationDao.countByUserIdAndReadFalse(currentUser.getId());
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long id) {
        Notification notification = getOwnedNotification(id);
        notification.setRead(true);
        return toResponse(notificationDao.save(notification));
    }

    @Override
    @Transactional
    public void markAllAsRead() {
        User currentUser = authService.getCurrentUser();
        List<Notification> unread = notificationDao.findByUserIdAndReadFalseOrderByCreatedAtDesc(currentUser.getId());
        for (Notification notification : unread) {
            notification.setRead(true);
        }
        notificationDao.saveAll(unread);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Notification notification = getOwnedNotification(id);
        notificationDao.delete(notification);
    }

    @Override
    @Transactional
    public NotificationResponse createNotification(
            User user,
            Task task,
            String title,
            String message,
            NotificationType type
    ) {
        Notification notification = Notification.builder()
                .user(user)
                .task(task)
                .title(title)
                .message(message)
                .type(type)
                .read(false)
                .build();
        return toResponse(notificationDao.save(notification));
    }

    private Notification getOwnedNotification(Long id) {
        User currentUser = authService.getCurrentUser();
        return notificationDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .read(notification.isRead())
                .taskId(notification.getTask() != null ? notification.getTask().getId() : null)
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
