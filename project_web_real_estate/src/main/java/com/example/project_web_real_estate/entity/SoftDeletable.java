package com.example.project_web_real_estate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Xóa mềm: bản ghi chỉ được đánh dấu is_deleted, không bị xóa khỏi CSDL. */
@Getter
@Setter
@MappedSuperclass
public abstract class SoftDeletable extends Auditable {

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void markDeleted() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
    }
}
