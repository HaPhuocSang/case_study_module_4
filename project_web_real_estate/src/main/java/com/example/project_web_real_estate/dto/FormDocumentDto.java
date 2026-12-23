package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FormDocumentDto {
    private String formDocumentCode;
    @NotBlank(message = "Chưa nhập đủ thông tin cần thiết")
    @Size(max = 200, message = "Tên hồ sơ tối đa 200 ký tự")
    private String title;
    @NotBlank(message = "Chưa nhập đủ thông tin cần thiết")
    @Size(max = 2000, message = "Nội dung tối đa 2000 ký tự")
    private String description;
    private String originalFileName;
    private String employeeCode;
    private String employeeName;
}
