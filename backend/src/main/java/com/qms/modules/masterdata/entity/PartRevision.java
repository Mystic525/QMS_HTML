package com.qms.modules.masterdata.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * 품번 Rev/Index/Version 이력 (패턴 A: 동일품번+Rev증가).
 */
@Entity
@Table(name = "part_revision")
@Getter
@Setter
public class PartRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_part_id", nullable = false)
    private CustomerPart customerPart;

    @Column(nullable = false, length = 50)
    private String revision;

    @Column(name = "rev_index", nullable = false)
    private Integer revIndex = 1;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
