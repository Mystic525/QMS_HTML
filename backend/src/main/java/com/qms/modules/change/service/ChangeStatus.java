package com.qms.modules.change.service;

import java.util.Map;
import java.util.Set;

/**
 * 변경 Workflow 상태 전이 규칙.
 * REQUESTED -> CLASSIFIED -> IMPACT_ASSESSED -> PPAP_DECIDED
 *           -> APPROVED -> EFFECTIVE -> DISTRIBUTED -> VERIFYING -> CLOSED
 * 대부분 단계에서 REJECTED 로 종료 가능.
 */
public final class ChangeStatus {

    public static final String REQUESTED = "REQUESTED";
    public static final String CLASSIFIED = "CLASSIFIED";
    public static final String IMPACT_ASSESSED = "IMPACT_ASSESSED";
    public static final String PPAP_DECIDED = "PPAP_DECIDED";
    public static final String APPROVED = "APPROVED";
    public static final String EFFECTIVE = "EFFECTIVE";
    public static final String DISTRIBUTED = "DISTRIBUTED";
    public static final String VERIFYING = "VERIFYING";
    public static final String CLOSED = "CLOSED";
    public static final String REJECTED = "REJECTED";

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            REQUESTED, Set.of(CLASSIFIED, REJECTED),
            CLASSIFIED, Set.of(IMPACT_ASSESSED, REJECTED),
            IMPACT_ASSESSED, Set.of(PPAP_DECIDED, REJECTED),
            PPAP_DECIDED, Set.of(APPROVED, REJECTED),
            APPROVED, Set.of(EFFECTIVE),
            EFFECTIVE, Set.of(DISTRIBUTED),
            DISTRIBUTED, Set.of(VERIFYING),
            VERIFYING, Set.of(CLOSED)
    );

    private ChangeStatus() {
    }

    public static boolean canTransit(String from, String to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }
}
