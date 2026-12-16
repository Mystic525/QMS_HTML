package com.qms.modules.processflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * 공정흐름도 버전. 상태: DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE.
 * 고객 품번(CustomerPart) 단위로 버전을 관리한다(버전 보존, 덮어쓰기 금지).
 */
@Entity
@Table(name = "process_version")
@Getter
@Setter
public class ProcessVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_part_id", nullable = false)
    private Long customerPartId;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(name = "rev_index", nullable = false)
    private Integer revIndex = 1;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
