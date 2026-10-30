package com.qms.integration.repository;

import com.qms.integration.entity.IntegrationJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntegrationJobRepository extends JpaRepository<IntegrationJob, Long> {
    // 멱등성: 동일 (source, entity, idempotencyKey) 중복 수신 방지
    Optional<IntegrationJob> findBySourceSystemAndEntityAndIdempotencyKey(
            String sourceSystem, String entity, String idempotencyKey);
    Page<IntegrationJob> findByStatus(String status, Pageable pageable);
}
