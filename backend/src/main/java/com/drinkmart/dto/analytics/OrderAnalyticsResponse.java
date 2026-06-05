package com.drinkmart.dto.analytics;

import lombok.*;

/**
 * DTO for order analytics — count breakdown by status.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class OrderAnalyticsResponse {

    private long totalOrders;
    private long completedOrders;
    private long pendingOrders;
    private long processingOrders;
    private long confirmedOrders;
    private long cancelledOrders;
    private long returnedOrders;
}
