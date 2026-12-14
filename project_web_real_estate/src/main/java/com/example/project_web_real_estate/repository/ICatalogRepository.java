package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface ICatalogRepository<T extends CatalogEntity> extends JpaRepository<T, Long> {

    Optional<T> findByCode(String code);

    /** Chỉ các giá trị còn hoạt động mới được đưa vào ô lựa chọn. */
    List<T> findByActiveTrueOrderByNameAsc();
}
