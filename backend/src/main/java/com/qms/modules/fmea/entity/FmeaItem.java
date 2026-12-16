package com.qms.modules.fmea.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * PFMEA 항목(실패모드/영향/원인/현 관리 + RPN + 개선조치).
 * severity/occurrence/detection 은 1~10, RPN = severity * occurrence * detection(서비스에서 계산/검증).
 */
@Entity
@Table(name = "pfmea_item")
@Getter
@Setter
public class FmeaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fmea_id", nullable = false)
    private Long fmeaId;

    @Column(name = "process_step_id", nullable = false)
    private Long processStepId;

    @Column(name = "failure_mode", nullable = false, length = 500)
    private String failureMode;

    @Column(name = "failure_effect", length = 500)
    private String failureEffect;

    @Column(nullable = false)
    private Integer severity;

    @Column(name = "failure_cause", length = 500)
    private String failureCause;

    @Column(nullable = false)
    private Integer occurrence;

    @Column(name = "current_control", length = 500)
    private String currentControl;

    @Column(nullable = false)
    private Integer detection;

    @Column(nullable = false)
    private Integer rpn;

    @Column(name = "action_recommended", length = 1000)
    private String actionRecommended;

    @Column(name = "action_owner", length = 100)
    private String actionOwner;

    @Column(name = "action_due_date")
    private LocalDate actionDueDate;

    @Column(name = "action_status", nullable = false, length = 30)
    private String actionStatus = "OPEN";

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
