package com.drinkmart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO for stock update requests.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class StockUpdateRequest {

    @NotNull(message = "Available stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer availableStock;

    @Min(value = 1, message = "Low stock threshold must be at least 1")
    private Integer lowStockThreshold;
}
