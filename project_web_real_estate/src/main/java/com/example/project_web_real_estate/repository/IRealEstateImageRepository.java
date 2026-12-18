package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.RealEstateImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface IRealEstateImageRepository extends JpaRepository<RealEstateImage, Long> {

    List<RealEstateImage> findByRealEstateId(Long realEstateId);

    long countByRealEstateId(Long realEstateId);

    /** Ảnh đại diện của nhiều bất động sản cùng lúc (dùng cho danh sách). */
    List<RealEstateImage> findByRealEstateIdInAndPrimaryImageTrue(Collection<Long> realEstateIds);
}
