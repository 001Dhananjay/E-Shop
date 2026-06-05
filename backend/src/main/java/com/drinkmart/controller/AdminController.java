package com.drinkmart.controller;

import com.drinkmart.dto.*;
import com.drinkmart.service.*;
import com.drinkmart.entity.AuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Admin controller — ROLE_ADMIN-only endpoints for product, category,
 * stock, image, and dashboard management.
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin management APIs (requires ROLE_ADMIN)")
public class AdminController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final StockService stockService;
    private final ImageService imageService;
    private final DashboardService dashboardService;
    private final ReviewService reviewService;
    private final AuditLogService auditLogService;

    // ==================== Dashboard ====================

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard analytics")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        DashboardResponse dashboard = dashboardService.getDashboardAnalytics();
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", dashboard));
    }

    // ==================== Product Management ====================

    @PostMapping("/products")
    @Operation(summary = "Add a new product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", product));
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully"));
    }

    @PatchMapping("/products/{id}/price")
    @Operation(summary = "Update product price and discount")
    public ResponseEntity<ApiResponse<ProductResponse>> updatePrice(
            @PathVariable Long id,
            @Valid @RequestBody PriceUpdateRequest request) {
        ProductResponse product = productService.updatePrice(id, request);
        return ResponseEntity.ok(ApiResponse.success("Price updated successfully", product));
    }

    @GetMapping("/products/low-stock")
    @Operation(summary = "Get products with low stock")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        List<ProductResponse> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(ApiResponse.success("Low stock products retrieved", products));
    }

    @GetMapping("/products/recently-updated")
    @Operation(summary = "Get recently updated products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getRecentlyUpdatedProducts() {
        List<ProductResponse> products = productService.getRecentlyUpdatedProducts();
        return ResponseEntity.ok(ApiResponse.success("Recently updated products retrieved", products));
    }

    // ==================== Category Management ====================

    @PostMapping("/categories")
    @Operation(summary = "Create a new category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", category));
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        CategoryResponse category = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", category));
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Delete a category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
    }

    // ==================== Stock Management ====================

    @GetMapping("/stock")
    @Operation(summary = "Get all stock records")
    public ResponseEntity<ApiResponse<List<StockResponse>>> getAllStock() {
        List<StockResponse> stocks = stockService.getAllStockRecords();
        return ResponseEntity.ok(ApiResponse.success("Stock records retrieved", stocks));
    }

    @GetMapping("/stock/{productId}")
    @Operation(summary = "Get stock by product ID")
    public ResponseEntity<ApiResponse<StockResponse>> getStockByProduct(@PathVariable Long productId) {
        StockResponse stock = stockService.getStockByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success("Stock retrieved", stock));
    }

    @PutMapping("/stock/{productId}")
    @Operation(summary = "Update stock for a product")
    public ResponseEntity<ApiResponse<StockResponse>> updateStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockUpdateRequest request) {
        StockResponse stock = stockService.updateStock(productId, request);
        return ResponseEntity.ok(ApiResponse.success("Stock updated successfully", stock));
    }

    @GetMapping("/stock/low")
    @Operation(summary = "Get items with low stock")
    public ResponseEntity<ApiResponse<List<StockResponse>>> getLowStockItems() {
        List<StockResponse> items = stockService.getLowStockItems();
        return ResponseEntity.ok(ApiResponse.success("Low stock items retrieved", items));
    }

    @GetMapping("/stock/out-of-stock")
    @Operation(summary = "Get out of stock items")
    public ResponseEntity<ApiResponse<List<StockResponse>>> getOutOfStockItems() {
        List<StockResponse> items = stockService.getOutOfStockItems();
        return ResponseEntity.ok(ApiResponse.success("Out of stock items retrieved", items));
    }

    // ==================== Stock Audit Logs ====================

    @GetMapping("/stock/audit-logs")
    @Operation(summary = "Get all stock audit logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllAuditLogs() {
        List<AuditLog> logs = auditLogService.getAllLogs();
        return ResponseEntity.ok(ApiResponse.success("Stock audit logs retrieved", logs));
    }

    @GetMapping("/stock/audit-logs/product/{productId}")
    @Operation(summary = "Get stock audit logs by product ID")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByProduct(@PathVariable Long productId) {
        List<AuditLog> logs = auditLogService.getLogsByProduct(productId);
        return ResponseEntity.ok(ApiResponse.success("Stock audit logs for product retrieved", logs));
    }

    // ==================== Image Management ====================

    @PostMapping(value = "/products/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload primary product image")
    public ResponseEntity<ApiResponse<String>> uploadProductImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        String imageUrl = imageService.uploadProductImage(id, file);
        return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully", imageUrl));
    }

    @PostMapping(value = "/products/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload additional product images")
    public ResponseEntity<ApiResponse<List<String>>> uploadProductImages(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {
        List<String> imageUrls = imageService.uploadProductImages(id, files);
        return ResponseEntity.ok(ApiResponse.success("Images uploaded successfully", imageUrls));
    }

    @DeleteMapping("/images/{imageId}")
    @Operation(summary = "Delete a product image")
    public ResponseEntity<ApiResponse<Void>> deleteImage(@PathVariable Long imageId) {
        imageService.deleteProductImage(imageId);
        return ResponseEntity.ok(ApiResponse.success("Image deleted successfully"));
    }

    // ==================== Review Management ====================

    @DeleteMapping("/reviews/{reviewId}")
    @Operation(summary = "Delete a review (admin)")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully"));
    }
}
