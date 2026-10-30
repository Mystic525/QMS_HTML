package com.qms.modules.auth.service;

import com.qms.modules.auth.entity.Role;
import com.qms.modules.auth.entity.User;
import com.qms.modules.auth.repository.RoleRepository;
import com.qms.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 최초 부팅 시 관리자 계정을 환경변수 기반으로 생성한다.
 * 비밀번호 해시를 SQL/소스에 저장하지 않기 위한 처리(Secret 미저장 원칙).
 * 이미 존재하면 skip.
 */
@Component
@ConditionalOnProperty(name = "qms.security.bootstrap-admin.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @org.springframework.beans.factory.annotation.Value("${qms.security.bootstrap-admin.username}")
    private String adminUsername;
    @org.springframework.beans.factory.annotation.Value("${qms.security.bootstrap-admin.password}")
    private String adminPassword;
    @org.springframework.beans.factory.annotation.Value("${qms.security.bootstrap-admin.display-name}")
    private String adminDisplayName;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(adminUsername)) {
            log.info("관리자 계정({}) 이미 존재 - bootstrap skip", adminUsername);
            return;
        }
        Role adminRole = roleRepository.findByCode("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN seed 누락 (V6 마이그레이션 확인)"));

        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setDisplayName(adminDisplayName);
        admin.setEnabled(true);
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);
        log.info("관리자 계정({}) 생성 완료", adminUsername);
    }
}
