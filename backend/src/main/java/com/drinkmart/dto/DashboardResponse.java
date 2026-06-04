package com.drinkmart.dto;

import lombok.*;

import java.util.Map;

/**
 * DTO for admin dashboard analytics.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DashboardResponse {

    private long totalProducts;
    private long totalCategories;
    private long totalUsers;
    private long lowStockProductCount;
    private long outOfStockProductCount;
    private Map<String, Long> categoryWiseProductCount;
    private Map<String, Long> categoryWiseStockCount;
}
