package com.drinkmart.controller;

import com.drinkmart.dto.ApiResponse;
import com.drinkmart.dto.analytics.*;
import com.drinkmart.service.ReportExportService;
import com.drinkmart.service.SalesAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Admin Analytics Controller — tracks sales, order trends, payment methods,
 * best-selling products, and stock health, with CSV/Excel/PDF exports.
 */
@RestController
@RequestMapping("/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Analytics", description = "Admin analytics and daily reporting APIs (requires ROLE_ADMIN)")
public class AnalyticsController {

    private final SalesAnalyticsService analyticsService;
    private final ReportExportService reportExportService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get overall sales dashboard metrics")
    public ResponseEntity<ApiResponse<SalesDashboardResponse>> getSalesDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        SalesDashboardResponse response = analyticsService.getSalesDashboard(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Dashboard analytics retrieved successfully", response));
    }

    @GetMapping("/item-wise")
    @Operation(summary = "Get detailed product-wise sales report")
    public ResponseEntity<ApiResponse<List<ItemWiseSalesResponse>>> getItemWiseSales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        List<ItemWiseSalesResponse> response = analyticsService.getItemWiseSales(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Item-wise sales retrieved successfully", response));
    }

    @GetMapping("/payments")
    @Operation(summary = "Get payment distribution and collection analytics")
    public ResponseEntity<ApiResponse<PaymentAnalyticsResponse>> getPaymentAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        PaymentAnalyticsResponse response = analyticsService.getPaymentAnalytics(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Payment analytics retrieved successfully", response));
    }

    @GetMapping("/orders")
    @Operation(summary = "Get order counts split by lifecycle status")
    public ResponseEntity<ApiResponse<OrderAnalyticsResponse>> getOrderAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        OrderAnalyticsResponse response = analyticsService.getOrderAnalytics(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Order analytics retrieved successfully", response));
    }

    @GetMapping("/top-selling")
    @Operation(summary = "Get top 10 best-selling products by quantity sold")
    public ResponseEntity<ApiResponse<List<TopProductResponse>>> getTopSelling(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        List<TopProductResponse> response = analyticsService.getTopSellingProducts(startDate, endDate, limit);
        return ResponseEntity.ok(ApiResponse.success("Top selling products retrieved successfully", response));
    }

    @GetMapping("/top-revenue")
    @Operation(summary = "Get top revenue-generating products")
    public ResponseEntity<ApiResponse<List<TopProductResponse>>> getTopRevenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        List<TopProductResponse> response = analyticsService.getTopRevenueProducts(startDate, endDate, limit);
        return ResponseEntity.ok(ApiResponse.success("Top revenue-generating products retrieved successfully", response));
    }

    @GetMapping("/category-sales")
    @Operation(summary = "Get category-wise sales distribution")
    public ResponseEntity<ApiResponse<List<CategorySalesResponse>>> getCategorySales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        List<CategorySalesResponse> response = analyticsService.getCategorySales(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Category sales retrieved successfully", response));
    }

    @GetMapping("/charts/daily")
    @Operation(summary = "Get daily sales totals chart data")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getDailySalesChart(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        ChartDataResponse response = analyticsService.getDailySalesChart(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Daily sales chart data retrieved", response));
    }

    @GetMapping("/charts/weekly")
    @Operation(summary = "Get weekly sales totals chart data")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getWeeklySalesChart(
            @RequestParam(defaultValue = "8") int weeks) {
        ChartDataResponse response = analyticsService.getWeeklySalesChart(weeks);
        return ResponseEntity.ok(ApiResponse.success("Weekly sales chart data retrieved", response));
    }

    @GetMapping("/charts/monthly")
    @Operation(summary = "Get monthly sales totals chart data")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getMonthlySalesChart(
            @RequestParam(defaultValue = "6") int months) {
        ChartDataResponse response = analyticsService.getMonthlySalesChart(months);
        return ResponseEntity.ok(ApiResponse.success("Monthly sales chart data retrieved", response));
    }

    @GetMapping("/charts/payment-method")
    @Operation(summary = "Get payment method distribution chart data")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getPaymentMethodDistribution(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        ChartDataResponse response = analyticsService.getPaymentMethodDistribution(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Payment method distribution chart data retrieved", response));
    }

    @GetMapping("/inventory")
    @Operation(summary = "Get current inventory tracking status")
    public ResponseEntity<ApiResponse<List<InventoryTrackingResponse>>> getInventoryTracking() {
        List<InventoryTrackingResponse> response = analyticsService.getInventoryTracking();
        return ResponseEntity.ok(ApiResponse.success("Inventory tracking data retrieved successfully", response));
    }

    @GetMapping("/inventory/low-stock")
    @Operation(summary = "Get active low stock alerts")
    public ResponseEntity<ApiResponse<List<InventoryTrackingResponse>>> getLowStockAlerts() {
        List<InventoryTrackingResponse> response = analyticsService.getLowStockAlerts();
        return ResponseEntity.ok(ApiResponse.success("Low stock alerts retrieved successfully", response));
    }

    // ==================== Report Export Endpoints ====================

    @GetMapping("/export/csv")
    @Operation(summary = "Export sales report as CSV")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        byte[] reportData = reportExportService.exportCsvReport(startDate, endDate);
        String filename = "sales_report_" + startDate + "_to_" + endDate + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(reportData);
    }

    @GetMapping("/export/excel")
    @Operation(summary = "Export sales report as Excel spreadsheet")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws IOException {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        byte[] reportData = reportExportService.exportExcelReport(startDate, endDate);
        String filename = "sales_report_" + startDate + "_to_" + endDate + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(reportData);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Export sales report as styled PDF")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();

        byte[] reportData = reportExportService.exportPdfReport(startDate, endDate);
        String filename = "sales_report_" + startDate + "_to_" + endDate + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportData);
    }
}
