package com.qms.modules.processflow.controller;

import com.qms.common.web.ApiResponse;
import com.qms.common.workflow.TransitionRequest;
import com.qms.modules.processflow.dto.ProcessStepRequest;
import com.qms.modules.processflow.dto.ProcessVersionRequest;
import com.qms.modules.processflow.entity.ProcessStep;
import com.qms.modules.processflow.entity.ProcessVersion;
import com.qms.modules.processflow.service.ProcessFlowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공정흐름도(Process Flow) API. (Phase 3 Quality Loop)
 * 권한: 조회 process-flow:read, 쓰기 process-flow:write, 승인 process-flow:approve.
 */
@RestController
@RequestMapping("/api/process-flow")
@RequiredArgsConstructor
public class ProcessFlowController {

    private final ProcessFlowService service;

    @GetMapping("/versions")
    @PreAuthorize("hasAuthority('process-flow:read')")
    public ApiResponse<List<ProcessVersion>> listVersions(@RequestParam Long customerPartId) {
        return ApiResponse.ok(service.listVersions(customerPartId));
    }

    @GetMapping("/versions/{id}")
    @PreAuthorize("hasAuthority('process-flow:read')")
    public ApiResponse<ProcessVersion> getVersion(@PathVariable Long id) {
        return ApiResponse.ok(service.getVersion(id));
    }

    @PostMapping("/versions")
    @PreAuthorize("hasAuthority('process-flow:write')")
    public ApiResponse<ProcessVersion> createVersion(@Valid @RequestBody ProcessVersionRequest req) {
        return ApiResponse.ok(service.createVersion(req));
    }

    /** 상태 전이. 승인(APPROVED)은 process-flow:approve 권한 필요. */
    @PostMapping("/versions/{id}/transit")
    @PreAuthorize("(#req.toStatus == 'APPROVED' and hasAuthority('process-flow:approve')) "
            + "or (#req.toStatus != 'APPROVED' and hasAuthority('process-flow:write'))")
    public ApiResponse<ProcessVersion> transitVersion(
            @PathVariable Long id, @Valid @RequestBody TransitionRequest req) {
        return ApiResponse.ok(service.transitVersion(id, req.toStatus(), req.comment()));
    }

    @GetMapping("/versions/{id}/steps")
    @PreAuthorize("hasAuthority('process-flow:read')")
    public ApiResponse<List<ProcessStep>> listSteps(@PathVariable Long id) {
        return ApiResponse.ok(service.listSteps(id));
    }

    @PostMapping("/steps")
    @PreAuthorize("hasAuthority('process-flow:write')")
    public ApiResponse<ProcessStep> createStep(@Valid @RequestBody ProcessStepRequest req) {
        return ApiResponse.ok(service.createStep(req));
    }
}
