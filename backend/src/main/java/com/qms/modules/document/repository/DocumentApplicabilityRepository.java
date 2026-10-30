package com.qms.modules.document.repository;

import com.qms.modules.document.entity.DocumentApplicability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentApplicabilityRepository extends JpaRepository<DocumentApplicability, Long> {
    List<DocumentApplicability> findByDocumentRevisionId(Long documentRevisionId);
    List<DocumentApplicability> findByCustomerPartId(Long customerPartId);
}
