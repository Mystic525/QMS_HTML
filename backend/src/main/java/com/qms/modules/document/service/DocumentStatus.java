package com.qms.modules.document.service;

import java.util.Map;
import java.util.Set;

/**
 * 문서 리비전 상태 전이 규칙.
 * DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE
 * (UNDER_REVIEW 에서 DRAFT 로 반려 가능)
 */
public final class DocumentStatus {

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

    private DocumentStatus() {
    }

    public static boolean canTransit(String from, String to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }
}
