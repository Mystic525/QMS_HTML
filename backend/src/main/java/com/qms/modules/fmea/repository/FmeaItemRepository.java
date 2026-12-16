package com.qms.modules.fmea.repository;

import com.qms.modules.fmea.entity.FmeaItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FmeaItemRepository extends JpaRepository<FmeaItem, Long> {
    List<FmeaItem> findByFmeaIdOrderByIdAsc(Long fmeaId);

    List<FmeaItem> findByFmeaIdOrderByRpnDesc(Long fmeaId);
}
