package com.drinkmart.service;

import com.drinkmart.dto.PriceUpdateRequest;
import com.drinkmart.dto.ProductRequest;
import com.drinkmart.dto.ProductResponse;
import com.drinkmart.entity.Category;
import com.drinkmart.entity.Product;
import com.drinkmart.entity.StockManagement;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.mapper.EntityMapper;
import com.drinkmart.repository.CategoryRepository;
import com.drinkmart.repository.OrderItemRepository;
import com.drinkmart.repository.ProductRepository;
import com.drinkmart.repository.StockManagementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Product management service — handles CRUD, search, filter, and price updates.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockManagementRepository stockManagementRepository;
    private final OrderItemRepository orderItemRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    // ======================== Public Read APIs ========================


    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(mapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return mapper.toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", "id", categoryId);
        }
        return productRepository.findByCategoryId(categoryId, pageable).map(mapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable).map(mapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchByCategory(Long categoryId, String keyword, Pageable pageable) {
        return productRepository.findByCategoryIdAndKeyword(categoryId, keyword, pageable)
                .map(mapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsWithDiscounts() {
        return productRepository.findProductsWithDiscount().stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getTopRatedProducts() {
        return productRepository.findTop10ByOrderByRatingDesc().stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByBrand(String brand, Pageable pageable) {
        return productRepository.findByBrandIgnoreCase(brand, pageable).map(mapper::toProductResponse);
    }

    // ======================== Admin CRUD APIs ========================

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Product product = mapper.toProductEntity(request, category);
        product = productRepository.save(product);

        // Auto-create stock management entry
        StockManagement sm = StockManagement.builder()
                .product(product)
                .availableStock(request.getStock())
                .lowStockThreshold(10)
                .build();
        stockManagementRepository.save(sm);

        log.info("Product created: {} (ID: {})", product.getProductName(), product.getId());
        return mapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        int prevStock = product.getStock() != null ? product.getStock() : 0;
        int newStock = request.getStock();
        if (newStock < prevStock) {
            throw new IllegalArgumentException("Stock cannot be reduced manually. Please use the POS module to sell products.");
        }

        mapper.updateProductFromRequest(product, request, category);
        product = productRepository.save(product);

        // Sync stock management
        final Product savedProduct = product;
        stockManagementRepository.findByProductId(id).ifPresent(sm -> {
            sm.setAvailableStock(newStock);
            stockManagementRepository.save(sm);
        });

        int diff = newStock - prevStock;
        if (diff > 0) {
            auditLogService.logStockChange(
                    "RESTOCK",
                    savedProduct.getId(),
                    savedProduct.getProductName(),
                    diff,
                    prevStock,
                    newStock,
                    "Manual stock increase via product editing."
            );
        }

        log.info("Product updated: {} (ID: {})", savedProduct.getProductName(), savedProduct.getId());
        return mapper.toProductResponse(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);
        orderItemRepository.setProductToNull(id);
        productRepository.delete(product);
        log.info("Product deleted: {} (ID: {})", product.getProductName(), id);
    }

    @Transactional
    public ProductResponse updatePrice(Long id, PriceUpdateRequest request) {
        Product product = findProductOrThrow(id);
        product.setPrice(request.getPrice());
        if (request.getDiscountPercentage() != null) {
            product.setDiscountPercentage(request.getDiscountPercentage());
        }
        product = productRepository.save(product);
        log.info("Product price updated: {} → ₹{}", product.getProductName(), request.getPrice());
        return mapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProductImage(Long id, String imageUrl) {
        Product product = findProductOrThrow(id);
        product.setImageUrl(imageUrl);
        product = productRepository.save(product);
        log.info("Product image updated: {} → {}", product.getProductName(), imageUrl);
        return mapper.toProductResponse(product);
    }

    // ======================== Admin Analytics ========================

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getRecentlyUpdatedProducts() {
        return productRepository.findTop10ByOrderByUpdatedAtDesc().stream()
                .map(mapper::toProductResponse)
                .collect(Collectors.toList());
    }

    // ======================== Helper ========================

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }
}
