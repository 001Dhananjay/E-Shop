package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO for payment analytics — online/cash breakdowns and method-wise distribution.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PaymentAnalyticsResponse {

    private BigDecimal totalOnlineToday;
    private BigDecimal totalCashToday;
    private BigDecimal totalCollectionToday;
    private long pendingPayments;
    private Map<String, BigDecimal> paymentMethodBreakdown;
}
