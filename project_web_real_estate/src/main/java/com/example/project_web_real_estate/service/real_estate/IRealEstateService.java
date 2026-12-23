package com.example.project_web_real_estate.service.real_estate;

import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.OptionDto;
import com.example.project_web_real_estate.dto.RealEstateDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRealEstateService {
    Page<RealEstateDto> search(String keyword, Long typeId, Long statusId, String city, String district, Integer page, Integer size);
    RealEstateDto findById(Long id);
    Long createRealEstate(RealEstateDto realEstateDto);
    void updateRealEstate(RealEstateDto realEstateDto);
    void deleteRealEstate(Long id);

    List<CustomerDto> findSellers();
    List<OptionDto> findTypes();
    List<OptionDto> findStatuses();
    List<OptionDto> findDirections();
    List<RealEstateDto> findBySeller(Long customerId);
}
