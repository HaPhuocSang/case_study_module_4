package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationTypeDto {
    private Long id;
    @NotBlank(message = "Tên loại thông báo không được để trống!")
    private String notificationTypeName;
}
