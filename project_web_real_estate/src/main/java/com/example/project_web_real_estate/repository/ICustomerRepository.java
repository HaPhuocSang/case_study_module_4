package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICustomerRepository extends JpaRepository<Customer, Long> {

    Page<Customer> findByIsDeletedFalse(Pageable pageable);

    Optional<Customer> findByIdAndIsDeletedFalse(Long id);

    boolean existsByPhoneAndIsDeletedFalse(String phone);

    boolean existsByPhoneAndIsDeletedFalseAndIdNot(String phone, Long id);

    /** Khách hàng chưa xóa có loại cho trước (BUYER/SELLER), dùng cho ô lựa chọn ở các chức năng sau. */
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.types t WHERE c.isDeleted = false AND t.code = :typeCode ORDER BY c.fullName")
    List<Customer> findActiveByTypeCode(@Param("typeCode") String typeCode);

    /** Tìm kiếm khách hàng chưa xóa theo họ tên, số điện thoại và loại khách hàng. */
    @Query("SELECT c FROM Customer c WHERE c.isDeleted = false "
            + "AND (:fullName IS NULL OR :fullName = '' OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) "
            + "AND (:phone IS NULL OR :phone = '' OR c.phone LIKE CONCAT('%', :phone, '%')) "
            + "AND (:typeId IS NULL OR c.id IN (SELECT c2.id FROM Customer c2 JOIN c2.types t WHERE t.id = :typeId))")
    Page<Customer> searchCustomers(@Param("fullName") String fullName, @Param("phone") String phone,
                                   @Param("typeId") Long typeId, Pageable pageable);

    /** Số bất động sản chưa xóa mà khách hàng đang sở hữu. */
    @Query("SELECT COUNT(r) FROM RealEstate r WHERE r.seller.id = :customerId AND r.isDeleted = false")
    long countActiveRealEstates(@Param("customerId") Long customerId);

    /** Số nhu cầu chưa xóa của khách hàng. */
    @Query("SELECT COUNT(n) FROM CustomerNeed n WHERE n.customer.id = :customerId AND n.isDeleted = false")
    long countActiveNeeds(@Param("customerId") Long customerId);
}
