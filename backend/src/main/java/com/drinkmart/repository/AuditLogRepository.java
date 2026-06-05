package com.drinkmart.repository;

import com.drinkmart.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Find logs associated with a product, ordered by latest first
    List<AuditLog> findByProductIdOrderByTimestampDesc(Long productId);

    // List all logs ordered by latest first
    List<AuditLog> findAllByOrderByTimestampDesc();
}
