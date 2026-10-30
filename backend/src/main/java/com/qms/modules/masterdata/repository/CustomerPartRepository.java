package com.qms.modules.masterdata.repository;

import com.qms.modules.masterdata.entity.CustomerPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerPartRepository extends JpaRepository<CustomerPart, Long> {
    List<CustomerPart> findByProductId(Long productId);
    boolean existsByCustomerIdAndCustomerPartNo(Long customerId, String customerPartNo);
}
