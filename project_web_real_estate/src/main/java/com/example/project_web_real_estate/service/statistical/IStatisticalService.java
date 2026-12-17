package com.example.project_web_real_estate.service.statistical;

import com.example.project_web_real_estate.dto.StatisticalDto;

import java.util.List;

public interface IStatisticalService {
    StatisticalDto getStatistical(Integer year, Integer month);
    List<Integer> getYearOptions();
}
