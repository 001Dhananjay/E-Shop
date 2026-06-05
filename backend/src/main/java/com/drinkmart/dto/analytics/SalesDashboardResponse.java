package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for the main sales dashboard summary.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SalesDashboardResponse {

    private BigDecimal totalSalesToday;
    private BigDecimal totalSalesThisWeek;
    private BigDecimal totalSalesThisMonth;

    private long totalOrders;
    private long completedOrders;
    private long pendingOrders;
    private long cancelledOrders;
    private long returnedOrders;
    private long processingOrders;

    private BigDecimal totalOnlineCollection;
    private BigDecimal totalCashCollection;
    private BigDecimal totalCollection;
    private long pendingPayments;

    private BigDecimal totalProfit;
    private double salesGrowthPercentage;
    private double orderGrowthPercentage;
}
