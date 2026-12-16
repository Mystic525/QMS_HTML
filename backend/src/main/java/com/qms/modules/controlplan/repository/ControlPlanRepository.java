package com.qms.modules.controlplan.repository;

import com.qms.modules.controlplan.entity.ControlPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlPlanRepository extends JpaRepository<ControlPlan, Long> {
    List<ControlPlan> findByProcessVersionIdOrderByRevIndexDesc(Long processVersionId);

    boolean existsByProcessVersionIdAndVersion(Long processVersionId, String version);
}
