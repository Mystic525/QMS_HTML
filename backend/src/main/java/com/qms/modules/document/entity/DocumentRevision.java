package com.qms.modules.document.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * 문서 리비전. 상태: DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE.
 * 원칙: 버전 보존(덮어쓰기 금지).
 */
@Entity
@Table(name = "document_revision")
@Getter
@Setter
public class DocumentRevision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(nullable = false, length = 50)
    private String revision;

    @Column(name = "rev_index", nullable = false)
    private Integer revIndex = 1;

    @Column(nullable = false, length = 30)
    private String status = "DRAFT";

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(length = 1000)
    private String summary;

    @Column(name = "change_reason", length = 1000)
    private String changeReason;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
