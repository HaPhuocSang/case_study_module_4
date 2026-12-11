package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPositionRepository extends JpaRepository<Position, Long> {
}
