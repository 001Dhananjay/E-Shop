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

        sm.setAvailableStock(request.getAvailableStock());
        if (request.getLowStockThreshold() != null) {
            sm.setLowStockThreshold(request.getLowStockThreshold());
        }
        sm = stockManagementRepository.save(sm);

        // Sync product.stock field
        Product product = sm.getProduct();
        product.setStock(request.getAvailableStock());
        productRepository.save(product);

        log.info("Stock updated for product '{}': available={}, threshold={}",
                product.getProductName(), sm.getAvailableStock(), sm.getLowStockThreshold());

        if (sm.isLowStock()) {
            log.warn("⚠️ LOW STOCK ALERT: Product '{}' has only {} units (threshold: {})",
                    product.getProductName(), sm.getAvailableStock(), sm.getLowStockThreshold());
        }

        return mapper.toStockResponse(sm);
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
