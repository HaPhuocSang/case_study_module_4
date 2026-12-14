package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface INotificationTypeRepository extends JpaRepository<NotificationType,Long> {
}
