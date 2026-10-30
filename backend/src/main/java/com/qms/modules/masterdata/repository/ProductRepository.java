package com.qms.modules.masterdata.repository;

import com.qms.modules.masterdata.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByInternalCode(String internalCode);
    Optional<Product> findByInternalCode(String internalCode);
    Page<Product> findByNameContainingIgnoreCaseOrInternalCodeContainingIgnoreCase(
            String name, String internalCode, Pageable pageable);
}
