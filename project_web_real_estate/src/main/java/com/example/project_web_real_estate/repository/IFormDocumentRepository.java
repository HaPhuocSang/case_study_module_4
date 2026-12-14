package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.FormDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IFormDocumentRepository extends JpaRepository<FormDocument, String> {
    @Query("SELECT d FROM FormDocument d WHERE d.isDeleted = false")
    Page<FormDocument> findAllNotDeleted(Pageable pageable);

    @Query("SELECT d FROM FormDocument d WHERE d.formDocumentCode = :formDocumentCode AND d.isDeleted = false")
    FormDocument findNotDeletedByFormDocumentCode(@Param("formDocumentCode") String formDocumentCode);
}
