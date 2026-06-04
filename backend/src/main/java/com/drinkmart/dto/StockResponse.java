package com.drinkmart.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for stock management responses.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class StockResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Integer availableStock;
    private Integer lowStockThreshold;
    private boolean lowStock;
    private LocalDateTime updatedAt;
}
