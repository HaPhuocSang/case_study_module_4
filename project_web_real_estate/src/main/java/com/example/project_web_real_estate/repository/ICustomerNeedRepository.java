package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.CustomerNeed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICustomerNeedRepository extends JpaRepository<CustomerNeed, Long> {

    Page<CustomerNeed> findByIsDeletedFalse(Pageable pageable);

    Optional<CustomerNeed> findByIdAndIsDeletedFalse(Long id);

    List<CustomerNeed> findByCustomerIdAndIsDeletedFalseOrderByIdDesc(Long customerId);

    long countByCustomerIdAndIsDeletedFalse(Long customerId);
}
