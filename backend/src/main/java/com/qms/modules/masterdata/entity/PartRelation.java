package com.qms.modules.masterdata.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 품번 관계 (패턴 B: 구품번 <-> 신품번). 승계 범위/근거 기록.
 * 원칙: 신규 품번 생성 시 과거 데이터 무조건 복사 금지. 관계와 승계 여부만 기록.
 */
@Entity
@Table(name = "part_relation")
@Getter
@Setter
public class PartRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predecessor_part_id", nullable = false)
    private CustomerPart predecessorPart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "successor_part_id", nullable = false)
    private CustomerPart successorPart;

    @Column(name = "relation_type", nullable = false, length = 50)
    private String relationType = "SUPERSEDE";

    @Column(name = "change_basis", length = 1000)
    private String changeBasis;

    @Column(name = "inherit_document", nullable = false)
    private boolean inheritDocument = false;

    @Column(name = "inherit_process", nullable = false)
    private boolean inheritProcess = false;

    @Column(name = "inherit_fmea", nullable = false)
    private boolean inheritFmea = false;

    @Column(name = "inherit_control_plan", nullable = false)
    private boolean inheritControlPlan = false;

    @Column(name = "inherit_inspection", nullable = false)
    private boolean inheritInspection = false;

    @Column(name = "applicability_note", length = 1000)
    private String applicabilityNote;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
