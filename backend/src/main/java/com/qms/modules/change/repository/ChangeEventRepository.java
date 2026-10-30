package com.qms.modules.change.repository;

import com.qms.modules.change.entity.ChangeEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangeEventRepository extends JpaRepository<ChangeEvent, Long> {
    boolean existsByChangeNo(String changeNo);
    Page<ChangeEvent> findByStatus(String status, Pageable pageable);
}
