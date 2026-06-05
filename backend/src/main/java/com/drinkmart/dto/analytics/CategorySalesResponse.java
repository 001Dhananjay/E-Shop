package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for category-wise sales breakdown.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CategorySalesResponse {

    private String categoryName;
    private Long totalQuantity;
    private BigDecimal totalRevenue;
}
