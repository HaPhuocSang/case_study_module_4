package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.EmployeeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEmployeeStatusRepository extends JpaRepository<EmployeeStatus, Long> {
}
