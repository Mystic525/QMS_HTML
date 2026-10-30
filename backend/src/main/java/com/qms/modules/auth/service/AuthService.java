package com.qms.modules.auth.service;

import com.qms.common.exception.BusinessException;
import com.qms.common.security.JwtTokenProvider;
import com.qms.modules.auth.dto.LoginRequest;
import com.qms.modules.auth.dto.LoginResponse;
import com.qms.modules.auth.entity.User;
import com.qms.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * 로그인 및 토큰 발급. 권한은 역할 코드 + 권한 코드 모두 JWT authorities 로 싣는다.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Value("${qms.security.jwt.access-token-ttl-seconds}")
    private long ttlSeconds;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException("AUTH_FAILED", "아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("AUTH_FAILED", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        List<String> authorities = collectAuthorities(user);
        String token = tokenProvider.generate(user.getUsername(), authorities);

        return new LoginResponse(token, "Bearer", ttlSeconds,
                user.getUsername(), user.getDisplayName(), authorities);
    }

    /**
     * 역할(ROLE_*)과 세부 권한(module:action)을 모두 반환.
     * @PreAuthorize("hasRole('ADMIN')") 및 hasAuthority('document:approve') 양쪽 지원.
     */
    private List<String> collectAuthorities(User user) {
        var set = new TreeSet<String>();
        user.getRoles().forEach(role -> {
            set.add(role.getCode()); // ROLE_ADMIN ...
            role.getPermissions().forEach(p -> set.add(p.getCode()));
        });
        return new ArrayList<>(set);
    }
}
