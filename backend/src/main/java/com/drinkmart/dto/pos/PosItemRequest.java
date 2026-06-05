package com.drinkmart.dto.pos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request DTO representing a single product line item in a POS cart transaction.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PosItemRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
