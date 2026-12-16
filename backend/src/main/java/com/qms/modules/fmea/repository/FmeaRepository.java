package com.qms.modules.fmea.repository;

import com.qms.modules.fmea.entity.Fmea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FmeaRepository extends JpaRepository<Fmea, Long> {
    List<Fmea> findByProcessVersionIdOrderByRevIndexDesc(Long processVersionId);

    boolean existsByProcessVersionIdAndVersion(Long processVersionId, String version);
}
