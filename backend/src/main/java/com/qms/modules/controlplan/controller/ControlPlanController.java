package com.qms.modules.controlplan.controller;

import com.qms.common.web.ApiResponse;
import com.qms.common.workflow.TransitionRequest;
import com.qms.modules.controlplan.dto.ControlPlanItemRequest;
import com.qms.modules.controlplan.dto.ControlPlanRequest;
import com.qms.modules.controlplan.entity.ControlPlan;
import com.qms.modules.controlplan.entity.ControlPlanItem;
import com.qms.modules.controlplan.service.ControlPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 관리계획서(Control Plan) API. (Phase 3 Quality Loop)
 * 권한: 조회 controlplan:read, 쓰기 controlplan:write, 승인 controlplan:approve.
 */
@RestController
@RequestMapping("/api/control-plan")
@RequiredArgsConstructor
public class ControlPlanController {

    private final ControlPlanService service;

    @GetMapping
    @PreAuthorize("hasAuthority('controlplan:read')")
    public ApiResponse<List<ControlPlan>> listByProcessVersion(@RequestParam Long processVersionId) {
        return ApiResponse.ok(service.listByProcessVersion(processVersionId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('controlplan:write')")
    public ApiResponse<ControlPlan> create(@Valid @RequestBody ControlPlanRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    /** 상태 전이. 승인(APPROVED)은 controlplan:approve 권한 필요. */
    @PostMapping("/{id}/transit")
    @PreAuthorize("(#req.toStatus == 'APPROVED' and hasAuthority('controlplan:approve')) "
            + "or (#req.toStatus != 'APPROVED' and hasAuthority('controlplan:write'))")
    public ApiResponse<ControlPlan> transit(@PathVariable Long id, @Valid @RequestBody TransitionRequest req) {
        return ApiResponse.ok(service.transit(id, req.toStatus(), req.comment()));
    }

    @GetMapping("/{id}/items")
    @PreAuthorize("hasAuthority('controlplan:read')")
    public ApiResponse<List<ControlPlanItem>> listItems(@PathVariable Long id) {
        return ApiResponse.ok(service.listItems(id));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAuthority('controlplan:write')")
    public ApiResponse<ControlPlanItem> addItem(@Valid @RequestBody ControlPlanItemRequest req) {
        return ApiResponse.ok(service.addItem(req));
    }
}
