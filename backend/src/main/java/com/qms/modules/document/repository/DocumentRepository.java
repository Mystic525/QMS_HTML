package com.qms.modules.document.repository;

import com.qms.modules.document.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    boolean existsByDocCode(String docCode);
    Page<Document> findByTitleContainingIgnoreCaseOrDocCodeContainingIgnoreCase(
            String title, String docCode, Pageable pageable);
}
