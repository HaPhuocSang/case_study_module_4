package com.example.project_web_real_estate.service.notification_type;

import com.example.project_web_real_estate.entity.NotificationType;
import com.example.project_web_real_estate.repository.INotificationTypeRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationTypeService implements INotificationTypeService {
    private final INotificationTypeRepository notificationTypeRepository;

    public NotificationTypeService(INotificationTypeRepository notificationTypeRepository) {
        this.notificationTypeRepository = notificationTypeRepository;
    }

    @Override
    public Iterable<NotificationType> findAll() {
        return notificationTypeRepository.findAll();
    }
}
