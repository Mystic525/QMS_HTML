package com.qms.modules.processflow.repository;

import com.qms.modules.processflow.entity.ProcessStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcessStepRepository extends JpaRepository<ProcessStep, Long> {
    List<ProcessStep> findByProcessVersionIdOrderByStepNoAsc(Long processVersionId);

    boolean existsByProcessVersionIdAndStepNo(Long processVersionId, Integer stepNo);
}
