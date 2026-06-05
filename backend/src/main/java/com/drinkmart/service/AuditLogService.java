package com.drinkmart.service;

import com.drinkmart.entity.AuditLog;
import com.drinkmart.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service orchestrating audit trail creation.
 */
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logStockChange(String action, Long productId, String productName, int qtyChanged, int prevStock, int newStock, String details) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";

        AuditLog log = AuditLog.builder()
                .action(action)
                .productId(productId)
                .productName(productName)
                .quantityChanged(qtyChanged)
                .previousStock(prevStock)
                .newStock(newStock)
                .performedBy(username)
                .details(details)
                .build();
                
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByProduct(Long productId) {
        return auditLogRepository.findByProductIdOrderByTimestampDesc(productId);
    }
}
