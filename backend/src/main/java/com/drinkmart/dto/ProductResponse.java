package com.drinkmart.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for product responses — clean public-facing representation.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String productName;
    private String brand;
    private String description;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private Integer stock;
    private String flavor;
    private String volume;
    private String imageUrl;
    private BigDecimal rating;
    private BigDecimal discountPercentage;
    private BigDecimal discountedPrice;
    private boolean inStock;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
