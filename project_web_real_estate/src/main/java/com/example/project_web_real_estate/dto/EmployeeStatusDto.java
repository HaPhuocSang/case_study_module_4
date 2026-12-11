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
public class EmployeeStatusDto {
    private Long id;
    @NotBlank(message = "Tên trạng thái nhân viên không được để trống!")
    private String employeeStatusName;
}
