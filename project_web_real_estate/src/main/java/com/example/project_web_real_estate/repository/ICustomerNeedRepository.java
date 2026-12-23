package com.example.project_web_real_estate.repository;

import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import com.example.project_web_real_estate.entity.CustomerNeed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICustomerNeedRepository extends JpaRepository<CustomerNeed, Long> {

    Page<CustomerNeed> findByIsDeletedFalse(Pageable pageable);

    Optional<CustomerNeed> findByIdAndIsDeletedFalse(Long id);

    List<CustomerNeed> findByCustomerIdAndIsDeletedFalseOrderByIdDesc(Long customerId);

    long countByCustomerIdAndIsDeletedFalse(Long customerId);

    /** Nhu cầu đang mở, chưa xóa và không có giao dịch đang xử lý. */
    @Query("SELECT n FROM CustomerNeed n WHERE n.isDeleted = false AND n.status.code = 'OPEN' AND n.customer.isDeleted = false "
            + "AND NOT EXISTS (SELECT t.id FROM Transaction t WHERE t.need.id = n.id AND t.status.code = 'PROCESSING')")
    List<CustomerNeed> findOpenNeeds();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT n FROM CustomerNeed n WHERE n.id = :id")
    Optional<CustomerNeed> lockNeed(@Param("id") Long id);

    /** Tìm kiếm/lọc nhu cầu chưa xóa theo khách hàng (tên hoặc số điện thoại), loại, trạng thái và khu vực. */
    @Query("SELECT n FROM CustomerNeed n WHERE n.isDeleted = false "
            + "AND (:keyword IS NULL OR :keyword = '' OR LOWER(n.customer.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "     OR n.customer.phone LIKE CONCAT('%', :keyword, '%')) "
            + "AND (:typeId IS NULL OR n.type.id = :typeId) "
            + "AND (:statusId IS NULL OR n.status.id = :statusId) "
            + "AND (:city IS NULL OR :city = '' OR LOWER(n.city) LIKE LOWER(CONCAT('%', :city, '%'))) "
            + "AND (:district IS NULL OR :district = '' OR LOWER(COALESCE(n.district, '')) LIKE LOWER(CONCAT('%', :district, '%')))")
    Page<CustomerNeed> searchNeeds(@Param("keyword") String keyword, @Param("typeId") Long typeId,
                                   @Param("statusId") Long statusId, @Param("city") String city,
                                   @Param("district") String district, Pageable pageable);
}
