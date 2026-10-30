package com.qms.modules.document.repository;

import com.qms.modules.document.entity.DocumentRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRevisionRepository extends JpaRepository<DocumentRevision, Long> {
    List<DocumentRevision> findByDocumentIdOrderByRevIndexDesc(Long documentId);
    boolean existsByDocumentIdAndRevision(Long documentId, String revision);
}
