package com.drinkmart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for updating product price.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PriceUpdateRequest {

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private BigDecimal discountPercentage;
}
