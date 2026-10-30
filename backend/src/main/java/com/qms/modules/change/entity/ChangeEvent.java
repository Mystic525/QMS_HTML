package com.qms.modules.change.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 변경 이벤트 (EO/ECN/4M/EWO/PCR).
 * Workflow: REQUESTED -> CLASSIFIED -> IMPACT_ASSESSED -> PPAP_DECIDED
 *           -> APPROVED -> EFFECTIVE -> DISTRIBUTED -> VERIFYING -> CLOSED (또는 REJECTED)
 */
@Entity
@Table(name = "change_event")
@Getter
@Setter
public class ChangeEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "change_no", nullable = false, unique = true, length = 100)
    private String changeNo;

    @Column(name = "change_type", nullable = false, length = 30)
    private String changeType;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 30)
    private String status = "REQUESTED";

    @Column(name = "change_pattern", length = 10)
    private String changePattern;

    @Column(name = "impact_document", nullable = false)
    private boolean impactDocument = false;
    @Column(name = "impact_process", nullable = false)
    private boolean impactProcess = false;
    @Column(name = "impact_fmea", nullable = false)
    private boolean impactFmea = false;
    @Column(name = "impact_control_plan", nullable = false)
    private boolean impactControlPlan = false;
    @Column(name = "impact_inspection", nullable = false)
    private boolean impactInspection = false;

    @Column(name = "requires_ppap")
    private Boolean requiresPpap;
    @Column(name = "requires_isir")
    private Boolean requiresIsir;
    @Column(name = "requires_ppa")
    private Boolean requiresPpa;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "requested_by", length = 100)
    private String requestedBy;

    @Column(name = "requested_at")
    private Instant requestedAt = Instant.now();

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();
}
