package com.qms.modules.masterdata.controller;

import com.qms.common.web.ApiResponse;
import com.qms.modules.masterdata.dto.*;
import com.qms.modules.masterdata.entity.CustomerPart;
import com.qms.modules.masterdata.entity.PartRelation;
import com.qms.modules.masterdata.entity.PartRevision;
import com.qms.modules.masterdata.service.MasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 기준정보/품번/Rev/PartRelation API.
 * 권한: 조회 masterdata:read, 쓰기 masterdata:write.
 */
@RestController
@RequestMapping("/api/masterdata")
@RequiredArgsConstructor
public class MasterDataController {

    private final MasterDataService service;

    // ---- Product ----
    @GetMapping("/products")
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<Page<ProductResponse>> listProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.listProducts(keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/products/{id}")
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<ProductResponse> getProduct(@PathVariable Long id) {
        return ApiResponse.ok(service.getProduct(id));
    }

    @PostMapping("/products")
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<ProductResponse> createProduct(@Valid @RequestBody ProductRequest req) {
        return ApiResponse.ok(service.createProduct(req));
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest req,
            @RequestParam(required = false, defaultValue = "수정") String reason) {
        return ApiResponse.ok(service.updateProduct(id, req, reason));
    }

    // ---- CustomerPart ----
    @GetMapping("/products/{productId}/parts")
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<List<CustomerPart>> listParts(@PathVariable Long productId) {
        return ApiResponse.ok(service.listCustomerParts(productId));
    }

    @PostMapping("/parts")
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<CustomerPart> createPart(@Valid @RequestBody CustomerPartRequest req) {
        return ApiResponse.ok(service.createCustomerPart(req));
    }

    // ---- PartRevision ----
    @GetMapping("/parts/{partId}/revisions")
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<List<PartRevision>> listRevisions(@PathVariable Long partId) {
        return ApiResponse.ok(service.listRevisions(partId));
    }

    @PostMapping("/revisions")
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<PartRevision> createRevision(@Valid @RequestBody PartRevisionRequest req) {
        return ApiResponse.ok(service.createRevision(req));
    }

    // ---- PartRelation ----
    @PostMapping("/relations")
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<PartRelation> createRelation(@Valid @RequestBody PartRelationRequest req) {
        return ApiResponse.ok(service.createRelation(req));
    }

    @GetMapping("/parts/{partId}/relations")
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<List<PartRelation>> relations(@PathVariable Long partId) {
        return ApiResponse.ok(service.relationsOf(partId));
    }
}
