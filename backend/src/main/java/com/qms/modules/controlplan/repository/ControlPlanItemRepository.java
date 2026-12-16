package com.qms.modules.controlplan.repository;

import com.qms.modules.controlplan.entity.ControlPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ControlPlanItemRepository extends JpaRepository<ControlPlanItem, Long> {
    List<ControlPlanItem> findByControlPlanIdOrderByIdAsc(Long controlPlanId);
}
