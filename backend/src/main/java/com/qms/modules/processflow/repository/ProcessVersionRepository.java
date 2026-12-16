package com.qms.modules.processflow.repository;

import com.qms.modules.processflow.entity.ProcessVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcessVersionRepository extends JpaRepository<ProcessVersion, Long> {
    List<ProcessVersion> findByCustomerPartIdOrderByRevIndexDesc(Long customerPartId);

    boolean existsByCustomerPartIdAndVersion(Long customerPartId, String version);
}
