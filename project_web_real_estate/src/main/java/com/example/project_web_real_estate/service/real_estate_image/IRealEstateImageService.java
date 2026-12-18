package com.example.project_web_real_estate.service.real_estate_image;

import com.example.project_web_real_estate.dto.RealEstateImageDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface IRealEstateImageService {
    List<RealEstateImageDto> findByRealEstateId(Long realEstateId);
    Map<Long, String> findPrimaryImageUrls(Collection<Long> realEstateIds);
    void upload(Long realEstateId, List<MultipartFile> files);
    void setPrimary(Long realEstateId, Long imageId);
    void delete(Long realEstateId, Long imageId);
}
