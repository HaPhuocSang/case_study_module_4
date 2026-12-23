package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Employee;
import com.example.project_web_real_estate.entity.RealEstate;
import com.example.project_web_real_estate.entity.Transaction;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ITransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findAllByOrderByIdDesc(Pageable pageable);

    boolean existsByRealEstateIdAndStatusCode(Long realEstateId, String statusCode);

    boolean existsByNeedIdAndStatusCode(Long needId, String statusCode);

    boolean existsByBuyerIdAndStatusCode(Long buyerId, String statusCode);

    /** Khóa dòng giao dịch để hai người không cùng đổi trạng thái một lúc. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transaction t WHERE t.id = :id")
    Optional<Transaction> lockTransaction(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t WHERE "
            + "(:keyword IS NULL OR :keyword = '' OR LOWER(t.code) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "  OR LOWER(t.buyer.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "  OR LOWER(t.seller.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "  OR LOWER(t.realEstate.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "AND (:statusId IS NULL OR t.status.id = :statusId)")
    Page<Transaction> searchTransactions(@Param("keyword") String keyword, @Param("statusId") Long statusId, Pageable pageable);

    @Query("SELECT r FROM RealEstate r WHERE r.isDeleted = false AND r.status.code = 'AVAILABLE' AND r.seller.isDeleted = false "
            + "AND NOT EXISTS (SELECT t.id FROM Transaction t WHERE t.realEstate.id = r.id AND t.status.code = 'PROCESSING') "
            + "ORDER BY r.title")
    List<RealEstate> findTradableRealEstates();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RealEstate r WHERE r.id = :id")
    Optional<RealEstate> lockRealEstate(@Param("id") Long id);

    @Query("SELECT e FROM Employee e WHERE e.account.username = :username AND e.account.isDeleted = false")
    Optional<Employee> findCurrentEmployee(@Param("username") String username);
}
