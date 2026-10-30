package com.qms.modules.auth.controller;

import com.qms.common.web.ApiResponse;
import com.qms.modules.auth.dto.LoginRequest;
import com.qms.modules.auth.dto.LoginResponse;
import com.qms.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 인증 API. /api/auth/login 은 공개, /me 는 토큰 필요.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(Authentication authentication) {
        List<String> authorities = authentication.getAuthorities().stream()
                .map(Object::toString).toList();
        return ApiResponse.ok(Map.of(
                "username", authentication.getName(),
                "authorities", authorities
        ));
    }
}
