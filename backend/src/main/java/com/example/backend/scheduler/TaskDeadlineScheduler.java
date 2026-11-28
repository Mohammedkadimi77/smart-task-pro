package com.example.backend.scheduler;

import com.example.backend.dao.TaskDao;
import com.example.backend.entity.Task;
import com.example.backend.enumtype.NotificationType;
import com.example.backend.enumtype.TaskStatus;
import com.example.backend.service.facade.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskDeadlineScheduler {

    private static final List<TaskStatus> CLOSED_STATUSES = List.of(TaskStatus.DONE, TaskStatus.CANCELLED);

    private final TaskDao taskDao;
    private final NotificationService notificationService;

    @Scheduled(fixedDelayString = "${app.scheduler.deadline-check-ms:60000}")
    @Transactional
    public void checkTaskDeadlines() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime upcomingWindow = now.plusHours(24);

        List<Task> upcomingTasks = taskDao.findByStatusNotInAndDueDateBetweenAndReminderSentFalse(
                CLOSED_STATUSES,
                now,
                upcomingWindow
        );
        for (Task task : upcomingTasks) {
            notificationService.createNotification(
                    task.getUser(),
                    task,
                    "Upcoming task deadline",
                    "Task '" + task.getTitle() + "' is due at " + task.getDueDate(),
                    NotificationType.DEADLINE_SOON
            );
            task.setReminderSent(true);
        }
        if (!upcomingTasks.isEmpty()) {
            taskDao.saveAll(upcomingTasks);
            log.debug("Sent upcoming deadline notifications for {} tasks", upcomingTasks.size());
        }

        List<Task> overdueTasks = taskDao.findByStatusNotInAndDueDateBeforeAndOverdueNotifiedFalse(
                CLOSED_STATUSES,
                now
        );
        for (Task task : overdueTasks) {
            notificationService.createNotification(
                    task.getUser(),
                    task,
                    "Task overdue",
                    "Task '" + task.getTitle() + "' is past its deadline (" + task.getDueDate() + ")",
                    NotificationType.DEADLINE_OVERDUE
            );
            task.setOverdueNotified(true);
        }
        if (!overdueTasks.isEmpty()) {
            taskDao.saveAll(overdueTasks);
            log.debug("Sent overdue notifications for {} tasks", overdueTasks.size());
        }
    }
}
