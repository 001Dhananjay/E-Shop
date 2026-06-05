package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for top-selling or top-revenue product entries.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TopProductResponse {

    private Long productId;
    private String productName;
    private String imageUrl;
    private Long quantitySold;
    private BigDecimal totalRevenue;
}
