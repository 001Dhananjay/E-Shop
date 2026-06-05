package com.drinkmart.service;

import com.drinkmart.dto.StockResponse;
import com.drinkmart.dto.StockUpdateRequest;
import com.drinkmart.entity.Product;
import com.drinkmart.entity.StockManagement;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.mapper.EntityMapper;
import com.drinkmart.repository.ProductRepository;
import com.drinkmart.repository.StockManagementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Stock management service — handles stock updates, low-stock alerts, and inventory queries.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final StockManagementRepository stockManagementRepository;
    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public StockResponse getStockByProductId(Long productId) {
        StockManagement sm = stockManagementRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock record", "productId", productId));
        return mapper.toStockResponse(sm);
    }

    @Transactional
    public StockResponse updateStock(Long productId, StockUpdateRequest request) {
        StockManagement sm = stockManagementRepository.findByProductId(productId)
                .orElseGet(() -> {
                    // Create stock entry if it doesn't exist
                    Product product = productRepository.findById(productId)
                            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
                    return StockManagement.builder()
                            .product(product)
                            .availableStock(0)
                            .lowStockThreshold(10)
                            .build();
                });

        int prevStock = sm.getAvailableStock();
        int newStock = request.getAvailableStock();

        // Enforce rule: Stock cannot be reduced manually
        if (newStock < prevStock) {
            throw new IllegalArgumentException("Stock cannot be reduced manually. Please use the POS module to sell products.");
        }

        sm.setAvailableStock(newStock);
        if (request.getLowStockThreshold() != null) {
            sm.setLowStockThreshold(request.getLowStockThreshold());
        }
        sm = stockManagementRepository.save(sm);

        // Sync product.stock field
        Product product = sm.getProduct();
        product.setStock(newStock);
        productRepository.save(product);

        // Audit manual restocks
        int diff = newStock - prevStock;
        if (diff > 0) {
            auditLogService.logStockChange(
                    "RESTOCK",
                    product.getId(),
                    product.getProductName(),
                    diff,
                    prevStock,
                    newStock,
                    "Manual inventory replenishment via Stock updates form."
            );
        }

        log.info("Stock updated for product '{}': available={}, threshold={}",
                product.getProductName(), sm.getAvailableStock(), sm.getLowStockThreshold());

        if (sm.isLowStock()) {
            log.warn("⚠️ LOW STOCK ALERT: Product '{}' has only {} units (threshold: {})",
                    product.getProductName(), sm.getAvailableStock(), sm.getLowStockThreshold());
        }

        return mapper.toStockResponse(sm);
    }

    @Transactional
    public void deductStockForSale(Long productId, int quantity, String orderNumber) {
        StockManagement sm = stockManagementRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock record", "productId", productId));

        int prevStock = sm.getAvailableStock();
        if (prevStock < quantity) {
            throw new IllegalArgumentException("Insufficient stock for product '" + sm.getProduct().getProductName() + 
                    "'. Available: " + prevStock + ", Requested: " + quantity);
        }

        int newStock = prevStock - quantity;
        sm.setAvailableStock(newStock);
        stockManagementRepository.save(sm);

        // Sync product.stock field
        Product product = sm.getProduct();
        product.setStock(newStock);
        productRepository.save(product);

        // Create audit log entry
        auditLogService.logStockChange(
                "POS_SALE",
                product.getId(),
                product.getProductName(),
                -quantity,
                prevStock,
                newStock,
                "Deducted for POS Sale Order " + orderNumber
        );

        log.info("Stock reduced via POS sale: Product '{}' (ID: {}), Qty: {}, Remaining: {}",
                product.getProductName(), productId, quantity, newStock);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getLowStockItems() {
        return stockManagementRepository.findLowStockItems().stream()
                .map(mapper::toStockResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getOutOfStockItems() {
        return stockManagementRepository.findOutOfStockItems().stream()
                .map(mapper::toStockResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getAllStockRecords() {
        return stockManagementRepository.findAll().stream()
                .map(mapper::toStockResponse)
                .collect(Collectors.toList());
    }
}
