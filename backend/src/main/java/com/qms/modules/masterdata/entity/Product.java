package com.qms.modules.masterdata.entity;

import com.qms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 내부 영구 제품/부품. internal_code 는 불변(원칙: 내부 영구 ID).
 */
@Entity
@Table(name = "product")
@Getter
@Setter
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "internal_code", nullable = false, unique = true, length = 100)
    private String internalCode;

    @Column(nullable = false, length = 300)
    private String name;

    @Column(length = 100)
    private String category;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(length = 1000)
    private String description;
}
