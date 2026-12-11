package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GenderDto {
    private Long id;
    @NotBlank(message = "Tên giới tính không được để trống!")
    private String genderName;
}
