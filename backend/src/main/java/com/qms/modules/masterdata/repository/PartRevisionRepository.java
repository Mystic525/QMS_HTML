package com.qms.modules.masterdata.repository;

import com.qms.modules.masterdata.entity.PartRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartRevisionRepository extends JpaRepository<PartRevision, Long> {
    List<PartRevision> findByCustomerPartIdOrderByRevIndexDesc(Long customerPartId);
    boolean existsByCustomerPartIdAndRevision(Long customerPartId, String revision);
}
