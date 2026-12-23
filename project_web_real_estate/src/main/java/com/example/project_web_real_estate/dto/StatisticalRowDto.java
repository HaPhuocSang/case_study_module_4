package com.example.project_web_real_estate.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StatisticalRowDto {
    private LocalDate date;
    private String location;
    private BigDecimal dealValue;
    private BigDecimal commissionRate;
    private BigDecimal income;

}
