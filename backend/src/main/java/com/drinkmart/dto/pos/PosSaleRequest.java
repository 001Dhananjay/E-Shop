package com.drinkmart.dto.pos;

import com.drinkmart.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

/**
 * Request DTO representing the checkout payload submitted by the Admin POS module.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PosSaleRequest {

    @NotEmpty(message = "Cart cannot be empty")
    @Valid
    private List<PosItemRequest> items;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private String customerName;
    private String customerPhone;
    private String notes;
}
