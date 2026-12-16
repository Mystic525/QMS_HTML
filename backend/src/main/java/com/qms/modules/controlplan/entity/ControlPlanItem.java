package com.qms.modules.controlplan.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 관리계획서 항목(관리특성/규격/관리방법/시료크기/주기/이상 시 대응계획).
 * ProcessStep 을 FK 로 참조한다(텍스트 검색 아닌 명시적 관계).
 */
@Entity
@Table(name = "control_plan_item")
@Getter
@Setter
public class ControlPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "control_plan_id", nullable = false)
    private Long controlPlanId;

    @Column(name = "process_step_id", nullable = false)
    private Long processStepId;

    @Column(nullable = false, length = 300)
    private String characteristic;

    @Column(length = 300)
    private String specification;

    @Column(name = "control_method", length = 300)
    private String controlMethod;

    @Column(name = "sample_size", length = 100)
    private String sampleSize;

    @Column(length = 100)
    private String frequency;

    @Column(name = "reaction_plan", length = 1000)
    private String reactionPlan;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
