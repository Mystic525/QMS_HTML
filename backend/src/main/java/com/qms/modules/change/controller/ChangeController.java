package com.qms.modules.change.controller;

import com.qms.common.web.ApiResponse;
import com.qms.modules.change.dto.*;
import com.qms.modules.change.entity.ChangeEvent;
import com.qms.modules.change.entity.ChangeTransition;
import com.qms.modules.change.entity.Effectivity;
import com.qms.modules.change.service.ChangeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 변경관리(EO/ECN/4M) API.
 * 권한: 조회 change:read, 쓰기 change:write, 승인(APPROVED/REJECTED) change:approve.
 */
@RestController
@RequestMapping("/api/changes")
@RequiredArgsConstructor
public class ChangeController {

    private final ChangeService service;

    public record TransitionRequest(@NotBlank String toStatus, String comment) {
    }

    @GetMapping
    @PreAuthorize("hasAuthority('change:read')")
    public ApiResponse<Page<ChangeEvent>> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.list(status, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('change:read')")
    public ApiResponse<ChangeEvent> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('change:write')")
    public ApiResponse<ChangeEvent> create(@Valid @RequestBody ChangeRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @PutMapping("/{id}/impact")
    @PreAuthorize("hasAuthority('change:write')")
    public ApiResponse<ChangeEvent> assessImpact(@PathVariable Long id,
                                                 @RequestBody ImpactRequest req) {
        return ApiResponse.ok(service.assessImpact(id, req));
    }

    @PutMapping("/{id}/ppap")
    @PreAuthorize("hasAuthority('change:write')")
    public ApiResponse<ChangeEvent> decidePpap(@PathVariable Long id,
                                               @RequestBody PpapDecisionRequest req) {
        return ApiResponse.ok(service.decidePpap(id, req));
    }

    /** 상태 전이. APPROVED/REJECTED 는 change:approve 권한 필요. */
    @PostMapping("/{id}/transit")
    @PreAuthorize("((#req.toStatus == 'APPROVED' or #req.toStatus == 'REJECTED') and hasAuthority('change:approve')) "
            + "or (#req.toStatus != 'APPROVED' and #req.toStatus != 'REJECTED' and hasAuthority('change:write'))")
    public ApiResponse<ChangeEvent> transit(@PathVariable Long id,
                                            @Valid @RequestBody TransitionRequest req) {
        return ApiResponse.ok(service.transit(id, req.toStatus(), req.comment()));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAuthority('change:read')")
    public ApiResponse<List<ChangeTransition>> history(@PathVariable Long id) {
        return ApiResponse.ok(service.history(id));
    }

    @PostMapping("/{id}/effectivity")
    @PreAuthorize("hasAuthority('change:write')")
    public ApiResponse<Effectivity> addEffectivity(@PathVariable Long id,
                                                   @RequestBody EffectivityRequest req) {
        return ApiResponse.ok(service.addEffectivity(id, req));
    }

    @GetMapping("/{id}/effectivity")
    @PreAuthorize("hasAuthority('change:read')")
    public ApiResponse<List<Effectivity>> effectivities(@PathVariable Long id) {
        return ApiResponse.ok(service.effectivities(id));
    }
}
