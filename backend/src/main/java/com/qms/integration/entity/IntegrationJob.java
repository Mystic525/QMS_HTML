package com.qms.integration.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 연동 작업. 멱등키/재시도/추적ID 보존.
 */
@Entity
@Table(name = "integration_job")
@Getter
@Setter
public class IntegrationJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_system", nullable = false, length = 30)
    private String sourceSystem;

    @Column(name = "target_system", nullable = false, length = 30)
    private String targetSystem;

    @Column(nullable = false, length = 10)
    private String direction; // IN / OUT

    @Column(nullable = false, length = 100)
    private String entity;

    @Column(name = "trigger_type", nullable = false, length = 30)
    private String triggerType = "MANUAL";

    @Column(name = "idempotency_key", length = 200)
    private String idempotencyKey;

    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retry", nullable = false)
    private Integer maxRetry = 3;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(name = "trace_id", length = 100)
    private String traceId;

    @Column(length = 100)
    private String owner;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();
}
