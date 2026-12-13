package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ITransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findAllByOrderByIdDesc(Pageable pageable);

    boolean existsByRealEstateIdAndStatusCode(Long realEstateId, String statusCode);
}
