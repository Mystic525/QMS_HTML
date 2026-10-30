package com.qms.modules.document.controller;

import com.qms.common.web.ApiResponse;
import com.qms.modules.document.dto.ApplicabilityRequest;
import com.qms.modules.document.dto.DocumentRequest;
import com.qms.modules.document.dto.RevisionRequest;
import com.qms.modules.document.entity.Document;
import com.qms.modules.document.entity.DocumentApplicability;
import com.qms.modules.document.entity.DocumentRevision;
import com.qms.modules.document.service.DocumentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 문서관리(DMS) API.
 * 권한: 조회 document:read, 쓰기 document:write, 승인 document:approve.
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService service;

    public record TransitionRequest(@NotBlank String toStatus, String comment) {
    }

    @GetMapping
    @PreAuthorize("hasAuthority('document:read')")
    public ApiResponse<Page<Document>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.list(keyword, PageRequest.of(page, size)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('document:write')")
    public ApiResponse<Document> create(@Valid @RequestBody DocumentRequest req) {
        return ApiResponse.ok(service.create(req));
    }

    @GetMapping("/{documentId}/revisions")
    @PreAuthorize("hasAuthority('document:read')")
    public ApiResponse<List<DocumentRevision>> revisions(@PathVariable Long documentId) {
        return ApiResponse.ok(service.listRevisions(documentId));
    }

    @PostMapping("/revisions")
    @PreAuthorize("hasAuthority('document:write')")
    public ApiResponse<DocumentRevision> createRevision(@Valid @RequestBody RevisionRequest req) {
        return ApiResponse.ok(service.createRevision(req));
    }

    /** 상태 전이. 승인(APPROVED)은 document:approve 권한 필요. */
    @PostMapping("/revisions/{revisionId}/transit")
    @PreAuthorize("(#req.toStatus == 'APPROVED' and hasAuthority('document:approve')) "
            + "or (#req.toStatus != 'APPROVED' and hasAuthority('document:write'))")
    public ApiResponse<DocumentRevision> transit(
            @PathVariable Long revisionId,
            @Valid @RequestBody TransitionRequest req) {
        return ApiResponse.ok(service.transit(revisionId, req.toStatus(), req.comment()));
    }

    @PostMapping("/applicability")
    @PreAuthorize("hasAuthority('document:write')")
    public ApiResponse<DocumentApplicability> addApplicability(
            @Valid @RequestBody ApplicabilityRequest req) {
        return ApiResponse.ok(service.addApplicability(req));
    }

    @GetMapping("/revisions/{revisionId}/applicability")
    @PreAuthorize("hasAuthority('document:read')")
    public ApiResponse<List<DocumentApplicability>> applicability(@PathVariable Long revisionId) {
        return ApiResponse.ok(service.applicabilityOfRevision(revisionId));
    }

    @GetMapping("/for-part/{customerPartId}")
    @PreAuthorize("hasAuthority('document:read')")
    public ApiResponse<List<DocumentApplicability>> documentsForPart(@PathVariable Long customerPartId) {
        return ApiResponse.ok(service.documentsForPart(customerPartId));
    }
}
