package com.qms.modules.auth.dto;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        String username,
        String displayName,
        List<String> authorities
) {
}
