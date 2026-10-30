package com.qms.modules.change.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 변경 상태 전이 이력(감사용, 덮어쓰기 금지). */
@Entity
@Table(name = "change_transition")
@Getter
@Setter
public class ChangeTransition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "change_event_id", nullable = false)
    private Long changeEventId;

    @Column(name = "from_status", length = 30)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 30)
    private String toStatus;

    @Column(length = 100)
    private String actor;

    @Column(length = 1000)
    private String comment;

    @Column(name = "occurred_at")
    private Instant occurredAt = Instant.now();
}
