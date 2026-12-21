package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;


@Repository
public interface INotificationRepository extends JpaRepository<Notification,Long> {
    @Query("SELECT n FROM Notification n WHERE n.isDeleted = false")
    Page<Notification> findAllNotDeleted(Pageable pageable);
    @Query("SELECT n FROM Notification n WHERE n.isDeleted = false AND n.notificationDate <= :now")
    Page<Notification> findAllPublished(@Param("now") LocalDateTime now, Pageable pageable);
    @Query("SELECT n FROM Notification n WHERE n.id = :id AND n.isDeleted = false")
    Notification findNotDeletedById(@Param("id") Long id);
    @Query("SELECT n FROM Notification n WHERE n.id = :id AND n.isDeleted = false AND n.notificationDate <= :now")
    Notification findPublishedById(@Param("id") Long id, @Param("now") LocalDateTime now);
}
