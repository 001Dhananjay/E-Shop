package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for item-wise (per-product) sales report.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ItemWiseSalesResponse {

    private Long productId;
    private String productName;
    private String categoryName;
    private Long quantitySold;
    private BigDecimal unitPrice;
    private BigDecimal totalRevenue;
    private BigDecimal costPrice;
    private BigDecimal profit;
}
