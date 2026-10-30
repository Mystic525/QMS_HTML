package com.qms.integration.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 연동 오류 큐(수동 재처리 대상). */
@Entity
@Table(name = "integration_error_queue")
@Getter
@Setter
public class IntegrationErrorQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @Column(name = "error_msg", length = 2000)
    private String errorMsg;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private boolean resolved = false;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
}
