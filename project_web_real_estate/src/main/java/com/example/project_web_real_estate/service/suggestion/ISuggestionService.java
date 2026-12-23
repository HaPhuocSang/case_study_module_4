package com.example.project_web_real_estate.service.suggestion;

import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.dto.RealEstateDto;

import java.util.List;

public interface ISuggestionService {
    List<RealEstateDto> findRealEstatesForNeed(Long needId);
    List<CustomerNeedDto> findNeedsForRealEstate(Long realEstateId);
}
