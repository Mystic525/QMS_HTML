package com.qms.integration.repository;

import com.qms.integration.entity.IntegrationErrorQueue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntegrationErrorQueueRepository extends JpaRepository<IntegrationErrorQueue, Long> {
    List<IntegrationErrorQueue> findByResolvedFalse();
}
