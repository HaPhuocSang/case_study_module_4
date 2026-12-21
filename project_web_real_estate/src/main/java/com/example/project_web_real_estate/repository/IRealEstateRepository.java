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

    /** Tìm kiếm/lọc bất động sản chưa xóa theo từ khóa, loại, trạng thái và khu vực. */
    @Query("SELECT r FROM RealEstate r WHERE r.isDeleted = false "
            + "AND (:keyword IS NULL OR :keyword = '' OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "     OR LOWER(r.addressDetail) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "AND (:typeId IS NULL OR r.type.id = :typeId) "
            + "AND (:statusId IS NULL OR r.status.id = :statusId) "
            + "AND (:city IS NULL OR :city = '' OR LOWER(r.city) LIKE LOWER(CONCAT('%', :city, '%'))) "
            + "AND (:district IS NULL OR :district = '' OR LOWER(r.district) LIKE LOWER(CONCAT('%', :district, '%')))")
    Page<RealEstate> searchRealEstates(@Param("keyword") String keyword, @Param("typeId") Long typeId,
                                       @Param("statusId") Long statusId, @Param("city") String city,
                                       @Param("district") String district, Pageable pageable);

    /** Bất động sản có giao dịch đang xử lý hay không (dùng khi xóa hoặc đổi chủ sở hữu). */
    @Query("SELECT COUNT(t) > 0 FROM Transaction t WHERE t.realEstate.id = :realEstateId AND t.status.code = 'PROCESSING'")
    boolean hasProcessingTransaction(@Param("realEstateId") Long realEstateId);
}
