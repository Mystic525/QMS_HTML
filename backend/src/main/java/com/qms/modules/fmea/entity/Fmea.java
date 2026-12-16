package com.qms.modules.fmea.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * PFMEA(공정 고장모드영향분석) 버전. 상태: DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE.
 * ProcessVersion 단위로 관리한다.
 */
@Entity
@Table(name = "pfmea")
@Getter
@Setter
public class Fmea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "process_version_id", nullable = false)
    private Long processVersionId;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(name = "rev_index", nullable = false)
    private Integer revIndex = 1;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
