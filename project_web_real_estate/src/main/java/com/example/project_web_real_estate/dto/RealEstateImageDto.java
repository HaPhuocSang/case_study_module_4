package com.example.project_web_real_estate.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RealEstateImageDto {
    private Long id;
    private String url;
    private boolean primary;
}
