package com.qms.common.workflow;

import java.util.Map;
import java.util.Set;

/**
 * Phase 3(Quality Loop) 모듈(공정흐름도/FMEA/관리계획서) 공통 버전 상태 전이 규칙.
 * DocumentStatus(문서관리) 와 동일한 전이 규칙을 공유 유틸로 분리하여 재사용한다.
 * DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE
 * (UNDER_REVIEW 에서 DRAFT 로 반려 가능)
 */
public final class WorkflowStatus {

    public static final String DRAFT = "DRAFT";
    public static final String UNDER_REVIEW = "UNDER_REVIEW";
    public static final String APPROVED = "APPROVED";
    public static final String RELEASED = "RELEASED";
    public static final String OBSOLETE = "OBSOLETE";

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            DRAFT, Set.of(UNDER_REVIEW),
            UNDER_REVIEW, Set.of(APPROVED, DRAFT),
            APPROVED, Set.of(RELEASED),
            RELEASED, Set.of(OBSOLETE),
            OBSOLETE, Set.of()
    );

    private WorkflowStatus() {
    }

    public static boolean canTransit(String from, String to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }
}
