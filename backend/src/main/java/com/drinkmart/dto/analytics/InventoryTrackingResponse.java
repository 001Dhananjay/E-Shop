package com.drinkmart.dto.analytics;

import lombok.*;

/**
 * DTO for inventory tracking per product.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InventoryTrackingResponse {

    private Long productId;
    private String productName;
    private String categoryName;
    private Integer currentStock;
    private Long soldQuantity;
    private Integer damagedQuantity;
    private Integer restockedQuantity;
    private boolean lowStock;
    private Integer threshold;
}
