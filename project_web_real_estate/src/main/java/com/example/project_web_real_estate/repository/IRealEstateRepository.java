package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.RealEstate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IRealEstateRepository extends JpaRepository<RealEstate, Long> {

    Page<RealEstate> findByIsDeletedFalse(Pageable pageable);

    Optional<RealEstate> findByIdAndIsDeletedFalse(Long id);

    List<RealEstate> findBySellerIdAndIsDeletedFalseOrderByIdDesc(Long sellerId);

    long countBySellerIdAndIsDeletedFalse(Long sellerId);
}
