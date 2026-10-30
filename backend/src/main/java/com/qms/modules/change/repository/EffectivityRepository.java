package com.qms.modules.change.repository;

import com.qms.modules.change.entity.Effectivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EffectivityRepository extends JpaRepository<Effectivity, Long> {
    List<Effectivity> findByChangeEventId(Long changeEventId);
}
