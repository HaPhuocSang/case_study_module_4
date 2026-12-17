package com.example.project_web_real_estate.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StatisticalDto {
    private int year;
    private Integer month;
    private long successCount;
    private BigDecimal totalDealValue;
    private BigDecimal totalIncome;
    private List<StatisticalRowDto> rows;
    private List<Long> monthlyCounts;
}
