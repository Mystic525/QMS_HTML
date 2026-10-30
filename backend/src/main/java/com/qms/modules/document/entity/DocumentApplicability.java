package com.qms.modules.document.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 문서 리비전의 적용성: 어떤 customer_part / part_revision 에 적용되는가.
 * 원칙: 텍스트 검색이 아닌 명시적 ID 관계로 연결.
 */
@Entity
@Table(name = "document_applicability")
@Getter
@Setter
public class DocumentApplicability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_revision_id", nullable = false)
    private Long documentRevisionId;

    @Column(name = "customer_part_id")
    private Long customerPartId;

    @Column(name = "part_revision_id")
    private Long partRevisionId;

    @Column(length = 500)
    private String note;
}
