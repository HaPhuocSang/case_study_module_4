package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    @NotBlank(message = "Chưa nhập tiêu đề thông báo!")
    @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
    private String title;
    @NotBlank(message = "Chưa nội dung thông báo!")
    @Size(max = 5000, message = "Nội dung tối đa 5000 ký tự")
    private String content;
    @NotNull(message = "Chưa nhập ngày thông báo")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime notificationDate;
    private String employeeCode;
    private String employeeName;
    @NotNull(message = "Chưa nhập loại thông báo!")
    private Long notificationTypeId;
    private String notificationTypeName;
}
