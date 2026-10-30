package com.qms.modules.change.repository;

import com.qms.modules.change.entity.ChangeTransition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChangeTransitionRepository extends JpaRepository<ChangeTransition, Long> {
    List<ChangeTransition> findByChangeEventIdOrderByOccurredAtAsc(Long changeEventId);
}
