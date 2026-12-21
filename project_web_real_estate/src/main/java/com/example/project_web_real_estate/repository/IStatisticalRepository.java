package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IStatisticalRepository extends JpaRepository<Transaction, Long> {
    @Query("SELECT t FROM Transaction t JOIN FETCH t.realEstate WHERE t.status.code = :statusCode AND t.completedAt >= :start AND t.completedAt < :end ORDER BY t.completedAt")
    List<Transaction> findByStatusAndCompletedBetween(@Param("statusCode") String statusCode, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
