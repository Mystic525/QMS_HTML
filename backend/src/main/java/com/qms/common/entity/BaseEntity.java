package com.qms.common.entity;

import com.qms.common.security.SecurityUtil;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

/**
 * 공통 감사 필드(생성/수정 사용자·시각). JPA Auditing 대신 명시적 라이프사이클 훅 사용.
 */
@MappedSuperclass
@Getter
public abstract class BaseEntity {

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        String user = SecurityUtil.currentUsername();
        this.createdAt = now;
        this.createdBy = user;
        this.updatedAt = now;
        this.updatedBy = user;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
        this.updatedBy = SecurityUtil.currentUsername();
    }
}
