package com.qms.integration.controller;

import com.qms.common.web.ApiResponse;
import com.qms.integration.entity.IntegrationErrorQueue;
import com.qms.integration.entity.IntegrationJob;
import com.qms.integration.service.IntegrationService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Integration Center API (SAP/MES/ERP).
 * 권한: 조회 integration:read, 실행 integration:run.
 */
@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
public class IntegrationController {

    private final IntegrationService service;

    public record PullRequest(
            @NotBlank String system,
            @NotBlank String entity,
            String idempotencyKey,
            Map<String, Object> params) {
    }

    public record PushRequest(
            @NotBlank String system,
            @NotBlank String entity,
            String idempotencyKey,
            Map<String, Object> payload) {
    }

    @GetMapping("/systems")
    @PreAuthorize("hasAuthority('integration:read')")
    public ApiResponse<List<String>> systems() {
        return ApiResponse.ok(service.registeredSystems());
    }

    @PostMapping("/pull")
    @PreAuthorize("hasAuthority('integration:run')")
    public ApiResponse<IntegrationJob> pull(@RequestBody PullRequest req) {
        return ApiResponse.ok(service.pull(req.system(), req.entity(),
                req.idempotencyKey(), req.params()));
    }

    @PostMapping("/push")
    @PreAuthorize("hasAuthority('integration:run')")
    public ApiResponse<IntegrationJob> push(@RequestBody PushRequest req) {
        return ApiResponse.ok(service.push(req.system(), req.entity(),
                req.idempotencyKey(), req.payload()));
    }

    @PostMapping("/jobs/{jobId}/retry")
    @PreAuthorize("hasAuthority('integration:run')")
    public ApiResponse<IntegrationJob> retry(@PathVariable Long jobId) {
        return ApiResponse.ok(service.retry(jobId));
    }

    @GetMapping("/error-queue")
    @PreAuthorize("hasAuthority('integration:read')")
    public ApiResponse<List<IntegrationErrorQueue>> errorQueue() {
        return ApiResponse.ok(service.errorQueue());
    }
}
