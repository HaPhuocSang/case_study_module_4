package com.example.project_web_real_estate.converter.notification;

import com.example.project_web_real_estate.dto.NotificationDto;
import com.example.project_web_real_estate.entity.Notification;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class NotificationToNotificationDtoConverter implements Converter<Notification, NotificationDto> {
    @Override
    public NotificationDto convert(Notification n) {
        NotificationDto dto = new NotificationDto();
        dto.setId(n.getId());
        dto.setTitle(n.getTitle());
        dto.setContent(n.getContent());
        dto.setNotificationDate(n.getNotificationDate());
        if (n.getNotificationType() != null) {
            dto.setNotificationTypeId(n.getNotificationType().getId());
            dto.setNotificationTypeName(n.getNotificationType().getNotificationTypeName());
        }
        if (n.getEmployee() != null) {
            dto.setEmployeeCode(n.getEmployee().getEmployeeCode());
            dto.setEmployeeName(n.getEmployee().getFullName());
        }
        return dto;
    }
}
