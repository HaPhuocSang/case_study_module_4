package com.example.project_web_real_estate.converter.notification;

import com.example.project_web_real_estate.dto.NotificationDto;
import com.example.project_web_real_estate.entity.Notification;
import com.example.project_web_real_estate.repository.INotificationRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class NotificationDtoToNotificationConverter implements Converter<NotificationDto, Notification> {
    private final INotificationRepository notificationRepository;

    public NotificationDtoToNotificationConverter(INotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification convert(NotificationDto notificationDto) {
        return notificationRepository.findNotDeletedById(notificationDto.getId());
    }
}
