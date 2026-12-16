package com.qms.modules.processflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 공정흐름도 단계(공정 스텝). FMEA/관리계획서 항목이 이 스텝을 FK 로 참조한다.
 */
@Entity
@Table(name = "process_step")
@Getter
@Setter
public class ProcessStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "process_version_id", nullable = false)
    private Long processVersionId;

    @Column(name = "step_no", nullable = false)
    private Integer stepNo;

    @Column(name = "step_name", nullable = false, length = 300)
    private String stepName;

    @Column(name = "step_type", length = 50)
    private String stepType;

    @Column(length = 200)
    private String equipment;

    @Column(length = 1000)
    private String description;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
