package com.example.project_web_real_estate.service.notification;

import com.example.project_web_real_estate.dto.NotificationDto;
import org.springframework.data.domain.Page;

public interface INotificationService {
    Page<NotificationDto> findAll(Integer page, Integer size);
    Page<NotificationDto> findAllNotificationsUntilNow(Integer page, Integer size);
    void createNotification(NotificationDto notificationDto, String username);
    void updateNotification(NotificationDto notificationDto, String username);
    void deleteNotification(Long id, String username);
    NotificationDto findNotification(Long id);
    NotificationDto findPublishedNotification(Long id);
}
