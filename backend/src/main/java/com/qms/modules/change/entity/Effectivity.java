package com.qms.modules.change.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** 적용(Effectivity): 적용일/공장/라인/LOT/Serial. */
@Entity
@Table(name = "effectivity")
@Getter
@Setter
public class Effectivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "change_event_id", nullable = false)
    private Long changeEventId;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(length = 100)
    private String plant;

    @Column(length = 100)
    private String line;

    @Column(name = "lot_no", length = 100)
    private String lotNo;

    @Column(name = "serial_from", length = 100)
    private String serialFrom;

    @Column(name = "serial_to", length = 100)
    private String serialTo;

    @Column(length = 500)
    private String note;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
}
