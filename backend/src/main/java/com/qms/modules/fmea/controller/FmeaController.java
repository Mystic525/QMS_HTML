package com.qms.modules.fmea.controller;

import com.qms.common.web.ApiResponse;
import com.qms.common.workflow.TransitionRequest;
import com.qms.modules.fmea.dto.FmeaItemActionRequest;
import com.qms.modules.fmea.dto.FmeaItemRequest;
import com.qms.modules.fmea.dto.FmeaRequest;
import com.qms.modules.fmea.entity.Fmea;
import com.qms.modules.fmea.entity.FmeaItem;
import com.qms.modules.fmea.service.FmeaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PFMEA API. (Phase 3 Quality Loop)
 * 권한: 조회 fmea:read, 쓰기 fmea:write, 승인 fmea:approve.
 */
@RestController
@RequestMapping("/api/fmea")
@RequiredArgsConstructor
public class FmeaController {

    private final FmeaService service;

    @GetMapping
    @PreAuthorize("hasAuthority('fmea:read')")
    public ApiResponse<List<Fmea>> listByProcessVersion(@RequestParam Long processVersionId) {
        return ApiResponse.ok(service.listByProcessVersion(processVersionId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('fmea:write')")
    public ApiResponse<Fmea> create(@Valid @RequestBody FmeaRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    /** 상태 전이. 승인(APPROVED)은 fmea:approve 권한 필요. */
    @PostMapping("/{id}/transit")
    @PreAuthorize("(#req.toStatus == 'APPROVED' and hasAuthority('fmea:approve')) "
            + "or (#req.toStatus != 'APPROVED' and hasAuthority('fmea:write'))")
    public ApiResponse<Fmea> transit(@PathVariable Long id, @Valid @RequestBody TransitionRequest req) {
        return ApiResponse.ok(service.transit(id, req.toStatus(), req.comment()));
    }

    @GetMapping("/{id}/items")
    @PreAuthorize("hasAuthority('fmea:read')")
    public ApiResponse<List<FmeaItem>> listItems(@PathVariable Long id) {
        return ApiResponse.ok(service.listItems(id));
    }

    @GetMapping("/{id}/top-risks")
    @PreAuthorize("hasAuthority('fmea:read')")
    public ApiResponse<List<FmeaItem>> topRisks(@PathVariable Long id) {
        return ApiResponse.ok(service.topRisks(id));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAuthority('fmea:write')")
    public ApiResponse<FmeaItem> addItem(@Valid @RequestBody FmeaItemRequest req) {
        return ApiResponse.ok(service.addItem(req));
    }

    @PutMapping("/items/{itemId}/action")
    @PreAuthorize("hasAuthority('fmea:write')")
    public ApiResponse<FmeaItem> updateAction(
            @PathVariable Long itemId, @Valid @RequestBody FmeaItemActionRequest req) {
        return ApiResponse.ok(service.updateAction(itemId, req.actionStatus(), req.comment()));
    }
}
