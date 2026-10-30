package com.qms.modules.masterdata.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * 고객(OEM)별 품번 매핑. 하나의 Product 에 여러 CustomerPart 매핑(패턴 D).
 */
@Entity
@Table(name = "customer_part")
@Getter
@Setter
public class CustomerPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "customer_part_no", nullable = false, length = 100)
    private String customerPartNo;

    @Column(name = "customer_part_name", length = 300)
    private String customerPartName;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", length = 100)
    private String createdBy;
}
