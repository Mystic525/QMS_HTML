package com.qms.modules.masterdata.repository;

import com.qms.modules.masterdata.entity.PartRelation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartRelationRepository extends JpaRepository<PartRelation, Long> {
    List<PartRelation> findByPredecessorPartId(Long predecessorPartId);
    List<PartRelation> findBySuccessorPartId(Long successorPartId);
}
