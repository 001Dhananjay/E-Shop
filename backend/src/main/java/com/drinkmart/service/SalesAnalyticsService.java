package com.drinkmart.service;

import com.drinkmart.dto.analytics.*;
import com.drinkmart.entity.OrderStatus;
import com.drinkmart.entity.PaymentMethod;
import com.drinkmart.entity.StockManagement;
import com.drinkmart.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Sales analytics service — aggregates order, payment, and inventory data
 * for the admin analytics dashboard.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SalesAnalyticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final StockManagementRepository stockManagementRepository;

    // ==================== Dashboard Summary ====================

    @Transactional(readOnly = true)
    public SalesDashboardResponse getSalesDashboard(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        // Today boundaries
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        // This week (Monday–Sunday)
        LocalDate weekStart = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
        LocalDateTime weekStartDt = weekStart.atStartOfDay();

        // This month
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        LocalDateTime monthStartDt = monthStart.atStartOfDay();

        BigDecimal salesToday = orderRepository.sumCompletedSalesBetween(todayStart, todayEnd);
        BigDecimal salesThisWeek = orderRepository.sumCompletedSalesBetween(weekStartDt, todayEnd);
        BigDecimal salesThisMonth = orderRepository.sumCompletedSalesBetween(monthStartDt, todayEnd);

        // Order counts in range
        Map<OrderStatus, Long> statusCounts = getOrderStatusCounts(start, end);
        long totalOrders = statusCounts.values().stream().mapToLong(Long::longValue).sum();

        // Payment totals
        BigDecimal onlineCollection = paymentRepository.sumOnlinePaymentsBetween(start, end);
        BigDecimal cashCollection = paymentRepository.sumCashPaymentsBetween(start, end);
        BigDecimal totalCollection = paymentRepository.sumAllCompletedBetween(start, end);
        long pendingPayments = paymentRepository.countPendingBetween(start, end);

        // Growth calculation (compare with previous period of same length)
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDateTime prevStart = startDate.minusDays(daysBetween).atStartOfDay();
        LocalDateTime prevEnd = startDate.minusDays(1).atTime(LocalTime.MAX);

        BigDecimal prevSales = orderRepository.sumCompletedSalesBetween(prevStart, prevEnd);
        long prevOrders = orderRepository.countByOrderDateBetween(prevStart, prevEnd);

        double salesGrowth = calculateGrowth(totalCollection, prevSales);
        double orderGrowth = calculateGrowth(BigDecimal.valueOf(totalOrders), BigDecimal.valueOf(prevOrders));

        // Calculate profit from completed order items
        List<Object[]> itemSales = orderItemRepository.findItemWiseSales(start, end);
        BigDecimal totalProfit = itemSales.stream()
                .map(row -> row[7] != null ? (BigDecimal) row[7] : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return SalesDashboardResponse.builder()
                .totalSalesToday(salesToday)
                .totalSalesThisWeek(salesThisWeek)
                .totalSalesThisMonth(salesThisMonth)
                .totalOrders(totalOrders)
                .completedOrders(statusCounts.getOrDefault(OrderStatus.COMPLETED, 0L))
                .pendingOrders(statusCounts.getOrDefault(OrderStatus.PENDING, 0L))
                .cancelledOrders(statusCounts.getOrDefault(OrderStatus.CANCELLED, 0L))
                .returnedOrders(statusCounts.getOrDefault(OrderStatus.RETURNED, 0L))
                .processingOrders(statusCounts.getOrDefault(OrderStatus.PROCESSING, 0L))
                .totalOnlineCollection(onlineCollection)
                .totalCashCollection(cashCollection)
                .totalCollection(totalCollection)
                .pendingPayments(pendingPayments)
                .totalProfit(totalProfit)
                .salesGrowthPercentage(salesGrowth)
                .orderGrowthPercentage(orderGrowth)
                .build();
    }

    // ==================== Item-Wise Sales ====================

    @Transactional(readOnly = true)
    public List<ItemWiseSalesResponse> getItemWiseSales(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        return orderItemRepository.findItemWiseSales(start, end).stream()
                .map(row -> ItemWiseSalesResponse.builder()
                        .productId((Long) row[0])
                        .productName((String) row[1])
                        .categoryName((String) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .unitPrice(row[4] != null ? toBigDecimal(row[4]) : BigDecimal.ZERO)
                        .totalRevenue(row[5] != null ? toBigDecimal(row[5]) : BigDecimal.ZERO)
                        .costPrice(row[6] != null ? toBigDecimal(row[6]) : BigDecimal.ZERO)
                        .profit(row[7] != null ? toBigDecimal(row[7]) : BigDecimal.ZERO)
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== Payment Analytics ====================

    @Transactional(readOnly = true)
    public PaymentAnalyticsResponse getPaymentAnalytics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        BigDecimal online = paymentRepository.sumOnlinePaymentsBetween(start, end);
        BigDecimal cash = paymentRepository.sumCashPaymentsBetween(start, end);
        BigDecimal total = paymentRepository.sumAllCompletedBetween(start, end);
        long pending = paymentRepository.countPendingBetween(start, end);

        // Method-wise breakdown
        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();
        List<Object[]> distribution = paymentRepository.findPaymentMethodDistribution(start, end);
        for (Object[] row : distribution) {
            breakdown.put(((PaymentMethod) row[0]).name(), toBigDecimal(row[1]));
        }

        return PaymentAnalyticsResponse.builder()
                .totalOnlineToday(online)
                .totalCashToday(cash)
                .totalCollectionToday(total)
                .pendingPayments(pending)
                .paymentMethodBreakdown(breakdown)
                .build();
    }

    // ==================== Order Analytics ====================

    @Transactional(readOnly = true)
    public OrderAnalyticsResponse getOrderAnalytics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        Map<OrderStatus, Long> counts = getOrderStatusCounts(start, end);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();

        return OrderAnalyticsResponse.builder()
                .totalOrders(total)
                .completedOrders(counts.getOrDefault(OrderStatus.COMPLETED, 0L))
                .pendingOrders(counts.getOrDefault(OrderStatus.PENDING, 0L))
                .processingOrders(counts.getOrDefault(OrderStatus.PROCESSING, 0L))
                .confirmedOrders(counts.getOrDefault(OrderStatus.CONFIRMED, 0L))
                .cancelledOrders(counts.getOrDefault(OrderStatus.CANCELLED, 0L))
                .returnedOrders(counts.getOrDefault(OrderStatus.RETURNED, 0L))
                .build();
    }

    // ==================== Top Products ====================

    @Transactional(readOnly = true)
    public List<TopProductResponse> getTopSellingProducts(LocalDate startDate, LocalDate endDate, int limit) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        return orderItemRepository.findTopSellingProducts(start, end).stream()
                .limit(limit)
                .map(row -> TopProductResponse.builder()
                        .productId((Long) row[0])
                        .productName((String) row[1])
                        .imageUrl((String) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .totalRevenue(toBigDecimal(row[4]))
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TopProductResponse> getTopRevenueProducts(LocalDate startDate, LocalDate endDate, int limit) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        return orderItemRepository.findTopRevenueProducts(start, end).stream()
                .limit(limit)
                .map(row -> TopProductResponse.builder()
                        .productId((Long) row[0])
                        .productName((String) row[1])
                        .imageUrl((String) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .totalRevenue(toBigDecimal(row[4]))
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== Category Sales ====================

    @Transactional(readOnly = true)
    public List<CategorySalesResponse> getCategorySales(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        return orderItemRepository.findCategorySales(start, end).stream()
                .map(row -> CategorySalesResponse.builder()
                        .categoryName((String) row[0])
                        .totalQuantity(((Number) row[1]).longValue())
                        .totalRevenue(toBigDecimal(row[2]))
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== Chart Data ====================

    @Transactional(readOnly = true)
    public ChartDataResponse getDailySalesChart(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Object[]> dailyTotals = orderRepository.findDailySalesTotals(start, end);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM");

        // Fill in missing dates with zero
        Map<LocalDate, BigDecimal> salesMap = new LinkedHashMap<>();
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            salesMap.put(d, BigDecimal.ZERO);
        }
        for (Object[] row : dailyTotals) {
            LocalDate date;
            if (row[0] instanceof java.sql.Date) {
                date = ((java.sql.Date) row[0]).toLocalDate();
            } else {
                date = (LocalDate) row[0];
            }
            salesMap.put(date, toBigDecimal(row[1]));
        }

        List<String> labels = salesMap.keySet().stream().map(d -> d.format(fmt)).collect(Collectors.toList());
        List<BigDecimal> values = new ArrayList<>(salesMap.values());

        return ChartDataResponse.builder().labels(labels).values(values).build();
    }

    @Transactional(readOnly = true)
    public ChartDataResponse getWeeklySalesChart(int weeks) {
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = weeks - 1; i >= 0; i--) {
            LocalDate weekEnd = today.minusWeeks(i);
            LocalDate weekStart = weekEnd.minusDays(6);
            BigDecimal total = orderRepository.sumCompletedSalesBetween(
                    weekStart.atStartOfDay(), weekEnd.atTime(LocalTime.MAX));
            labels.add(weekStart.format(DateTimeFormatter.ofPattern("dd MMM")) + " - " +
                       weekEnd.format(DateTimeFormatter.ofPattern("dd MMM")));
            values.add(total);
        }

        return ChartDataResponse.builder().labels(labels).values(values).build();
    }

    @Transactional(readOnly = true)
    public ChartDataResponse getMonthlySalesChart(int months) {
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthDate = today.minusMonths(i);
            LocalDate monthStart = monthDate.withDayOfMonth(1);
            LocalDate monthEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth());
            BigDecimal total = orderRepository.sumCompletedSalesBetween(
                    monthStart.atStartOfDay(), monthEnd.atTime(LocalTime.MAX));
            labels.add(monthDate.format(DateTimeFormatter.ofPattern("MMM yyyy")));
            values.add(total);
        }

        return ChartDataResponse.builder().labels(labels).values(values).build();
    }

    @Transactional(readOnly = true)
    public ChartDataResponse getPaymentMethodDistribution(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Object[]> distribution = paymentRepository.findPaymentMethodDistribution(start, end);
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();

        for (Object[] row : distribution) {
            labels.add(formatPaymentMethod((PaymentMethod) row[0]));
            values.add(toBigDecimal(row[1]));
        }

        return ChartDataResponse.builder().labels(labels).values(values).build();
    }

    // ==================== Inventory Tracking ====================

    @Transactional(readOnly = true)
    public List<InventoryTrackingResponse> getInventoryTracking() {
        List<StockManagement> stocks = stockManagementRepository.findAll();

        // Get sold quantities from all time completed orders
        LocalDateTime allTimeStart = LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime allTimeEnd = LocalDateTime.now();
        List<Object[]> itemSales = orderItemRepository.findTopSellingProducts(allTimeStart, allTimeEnd);
        Map<Long, Long> soldMap = new HashMap<>();
        for (Object[] row : itemSales) {
            soldMap.put((Long) row[0], ((Number) row[3]).longValue());
        }

        return stocks.stream()
                .map(sm -> InventoryTrackingResponse.builder()
                        .productId(sm.getProduct().getId())
                        .productName(sm.getProduct().getProductName())
                        .categoryName(sm.getProduct().getCategory().getCategoryName())
                        .currentStock(sm.getAvailableStock())
                        .soldQuantity(soldMap.getOrDefault(sm.getProduct().getId(), 0L))
                        .damagedQuantity(0) // placeholder — can be extended
                        .restockedQuantity(0) // placeholder — can be extended
                        .lowStock(sm.isLowStock())
                        .threshold(sm.getLowStockThreshold())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryTrackingResponse> getLowStockAlerts() {
        return getInventoryTracking().stream()
                .filter(InventoryTrackingResponse::isLowStock)
                .collect(Collectors.toList());
    }

    // ==================== Helpers ====================

    private Map<OrderStatus, Long> getOrderStatusCounts(LocalDateTime start, LocalDateTime end) {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        List<Object[]> rows = orderRepository.countByStatusBetween(start, end);
        for (Object[] row : rows) {
            counts.put((OrderStatus) row[0], ((Number) row[1]).longValue());
        }
        return counts;
    }

    private double calculateGrowth(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return current != null && current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        }
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Double) return BigDecimal.valueOf((Double) value);
        if (value instanceof Long) return BigDecimal.valueOf((Long) value);
        if (value instanceof Integer) return BigDecimal.valueOf((Integer) value);
        return new BigDecimal(value.toString());
    }

    private String formatPaymentMethod(PaymentMethod method) {
        return switch (method) {
            case UPI -> "UPI";
            case CARD -> "Card";
            case NET_BANKING -> "Net Banking";
            case CASH -> "Cash";
        };
    }
}
