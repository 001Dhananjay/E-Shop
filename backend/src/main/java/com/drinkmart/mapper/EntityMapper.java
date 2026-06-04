package com.drinkmart.mapper;

import com.drinkmart.dto.*;
import com.drinkmart.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Centralised mapper — converts between entity and DTO layers.
 * Keeps conversion logic out of services for cleaner separation.
 */
@Component
public class EntityMapper {

    // ===================== Product =====================

    public ProductResponse toProductResponse(Product product) {
        BigDecimal discountedPrice = calculateDiscountedPrice(product.getPrice(), product.getDiscountPercentage());

        return ProductResponse.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getCategoryName())
                .price(product.getPrice())
                .stock(product.getStock())
                .flavor(product.getFlavor())
                .volume(product.getVolume())
                .imageUrl(product.getImageUrl())
                .rating(product.getRating())
                .discountPercentage(product.getDiscountPercentage())
                .discountedPrice(discountedPrice)
                .inStock(product.getStock() > 0)
                .imageUrls(product.getImages() != null
                        ? product.getImages().stream().map(ProductImage::getImageUrl).collect(Collectors.toList())
                        : Collections.emptyList())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public Product toProductEntity(ProductRequest request, Category category) {
        return Product.builder()
                .productName(request.getProductName())
                .brand(request.getBrand())
                .description(request.getDescription())
                .category(category)
                .price(request.getPrice())
                .stock(request.getStock())
                .flavor(request.getFlavor())
                .volume(request.getVolume())
                .rating(request.getRating() != null ? request.getRating() : BigDecimal.ZERO)
                .discountPercentage(request.getDiscountPercentage() != null ? request.getDiscountPercentage() : BigDecimal.ZERO)
                .build();
    }

    public void updateProductFromRequest(Product product, ProductRequest request, Category category) {
        product.setProductName(request.getProductName());
        product.setBrand(request.getBrand());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setFlavor(request.getFlavor());
        product.setVolume(request.getVolume());
        if (request.getRating() != null) product.setRating(request.getRating());
        if (request.getDiscountPercentage() != null) product.setDiscountPercentage(request.getDiscountPercentage());
    }

    // ===================== Category =====================

    public CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .productCount(category.getProducts() != null ? category.getProducts().size() : 0)
                .build();
    }

    public Category toCategoryEntity(CategoryRequest request) {
        return Category.builder()
                .categoryName(request.getCategoryName())
                .description(request.getDescription())
                .build();
    }

    // ===================== Stock =====================

    public StockResponse toStockResponse(StockManagement sm) {
        return StockResponse.builder()
                .id(sm.getId())
                .productId(sm.getProduct().getId())
                .productName(sm.getProduct().getProductName())
                .availableStock(sm.getAvailableStock())
                .lowStockThreshold(sm.getLowStockThreshold())
                .lowStock(sm.isLowStock())
                .updatedAt(sm.getUpdatedAt())
                .build();
    }

    // ===================== Review =====================

    public ReviewResponse toReviewResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .username(review.getUsername())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    public Review toReviewEntity(ReviewRequest request, Product product) {
        return Review.builder()
                .product(product)
                .username(request.getUsername())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
    }

    // ===================== Helpers =====================

    private BigDecimal calculateDiscountedPrice(BigDecimal price, BigDecimal discountPercentage) {
        if (price == null || discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) <= 0) {
            return price;
        }
        BigDecimal discount = price.multiply(discountPercentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return price.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }
}
