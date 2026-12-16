package com.qms.common.workflow;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 3 모듈(공정흐름도/FMEA/관리계획서) 공통 버전 상태 전이 규칙 단위 테스트.
 * DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE (UNDER_REVIEW -> DRAFT 반려 허용)
 */
class WorkflowStatusTest {

    @Test
    void draftCanOnlyMoveToUnderReview() {
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.DRAFT, WorkflowStatus.UNDER_REVIEW)).isTrue();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.DRAFT, WorkflowStatus.APPROVED)).isFalse();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.DRAFT, WorkflowStatus.RELEASED)).isFalse();
    }

    @Test
    void underReviewCanBeApprovedOrRejectedBackToDraft() {
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.UNDER_REVIEW, WorkflowStatus.APPROVED)).isTrue();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.UNDER_REVIEW, WorkflowStatus.DRAFT)).isTrue();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.UNDER_REVIEW, WorkflowStatus.RELEASED)).isFalse();
    }

    @Test
    void approvedCanOnlyMoveToReleased() {
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.APPROVED, WorkflowStatus.RELEASED)).isTrue();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.APPROVED, WorkflowStatus.OBSOLETE)).isFalse();
    }

    @Test
    void releasedCanOnlyMoveToObsolete() {
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.RELEASED, WorkflowStatus.OBSOLETE)).isTrue();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.RELEASED, WorkflowStatus.DRAFT)).isFalse();
    }

    @Test
    void obsoleteIsTerminal() {
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.OBSOLETE, WorkflowStatus.DRAFT)).isFalse();
        assertThat(WorkflowStatus.canTransit(WorkflowStatus.OBSOLETE, WorkflowStatus.UNDER_REVIEW)).isFalse();
    }

    @Test
    void unknownStatusHasNoAllowedTransitions() {
        assertThat(WorkflowStatus.canTransit("UNKNOWN", WorkflowStatus.DRAFT)).isFalse();
    }
}
