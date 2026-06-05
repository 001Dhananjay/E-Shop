package com.drinkmart.dto.pos;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO returning details of a successfully processed POS sale transaction.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PosSaleResponse {
    private Long orderId;
    private String orderNumber;
    private String customerName;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private List<ItemResponse> items;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class ItemResponse {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal discountPercentage;
        private BigDecimal totalPrice;
    }
}
