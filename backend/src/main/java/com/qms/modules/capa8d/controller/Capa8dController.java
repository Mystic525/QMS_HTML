package com.qms.modules.capa8d.controller;

import com.qms.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * [STUB] 8D/CAPA 모듈.
 * Phase 2 범위 밖(스텁). 실제 CSR/고객 매뉴얼/인터페이스 사양 확인 전까지 '미검증'.
 * 엔티티/서비스는 후속 Phase 에서 구현한다.
 */
@RestController
@RequestMapping("/api/capa-8d")
@RequiredArgsConstructor
public class Capa8dController {

    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> status() {
        return ApiResponse.ok(Map.of(
                "module", "capa-8d",
                "description", "8D/CAPA",
                "status", "stub",
                "verified", false,
                "note", "Phase 2 범위 밖 - 후속 구현 예정"
        ));
    }
}
