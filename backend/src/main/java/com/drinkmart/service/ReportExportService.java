package com.drinkmart.service;

import com.drinkmart.dto.analytics.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Report export service — generates PDF, Excel, and CSV reports
 * from sales analytics data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportExportService {

    private final SalesAnalyticsService analyticsService;

    // ==================== CSV Export ====================

    public byte[] exportCsvReport(LocalDate startDate, LocalDate endDate) {
        StringBuilder csv = new StringBuilder();
        String dateRange = startDate.format(DateTimeFormatter.ISO_DATE) + " to " + endDate.format(DateTimeFormatter.ISO_DATE);

        // Header
        csv.append("DrinkMart Sales Report\n");
        csv.append("Period: ").append(dateRange).append("\n");
        csv.append("Generated: ").append(LocalDate.now().format(DateTimeFormatter.ISO_DATE)).append("\n\n");

        // Dashboard Summary
        SalesDashboardResponse dashboard = analyticsService.getSalesDashboard(startDate, endDate);
        csv.append("=== SALES SUMMARY ===\n");
        csv.append("Metric,Value\n");
        csv.append("Total Sales Today,").append(dashboard.getTotalSalesToday()).append("\n");
        csv.append("Total Sales This Week,").append(dashboard.getTotalSalesThisWeek()).append("\n");
        csv.append("Total Sales This Month,").append(dashboard.getTotalSalesThisMonth()).append("\n");
        csv.append("Total Collection,").append(dashboard.getTotalCollection()).append("\n");
        csv.append("Online Collection,").append(dashboard.getTotalOnlineCollection()).append("\n");
        csv.append("Cash Collection,").append(dashboard.getTotalCashCollection()).append("\n");
        csv.append("Total Profit,").append(dashboard.getTotalProfit()).append("\n");
        csv.append("Total Orders,").append(dashboard.getTotalOrders()).append("\n");
        csv.append("Completed Orders,").append(dashboard.getCompletedOrders()).append("\n");
        csv.append("Pending Orders,").append(dashboard.getPendingOrders()).append("\n");
        csv.append("Cancelled Orders,").append(dashboard.getCancelledOrders()).append("\n\n");

        // Product-wise Sales
        List<ItemWiseSalesResponse> itemSales = analyticsService.getItemWiseSales(startDate, endDate);
        csv.append("=== PRODUCT-WISE SALES ===\n");
        csv.append("Product ID,Product Name,Category,Qty Sold,Unit Price,Total Revenue,Cost Price,Profit\n");
        for (ItemWiseSalesResponse item : itemSales) {
            csv.append(item.getProductId()).append(",")
               .append(escapeCsv(item.getProductName())).append(",")
               .append(escapeCsv(item.getCategoryName())).append(",")
               .append(item.getQuantitySold()).append(",")
               .append(item.getUnitPrice()).append(",")
               .append(item.getTotalRevenue()).append(",")
               .append(item.getCostPrice()).append(",")
               .append(item.getProfit()).append("\n");
        }

        // Payment Summary
        PaymentAnalyticsResponse payments = analyticsService.getPaymentAnalytics(startDate, endDate);
        csv.append("\n=== PAYMENT SUMMARY ===\n");
        csv.append("Payment Method,Amount\n");
        if (payments.getPaymentMethodBreakdown() != null) {
            payments.getPaymentMethodBreakdown().forEach((method, amount) ->
                    csv.append(method).append(",").append(amount).append("\n"));
        }

        return csv.toString().getBytes();
    }

    // ==================== Excel Export ====================

    public byte[] exportExcelReport(LocalDate startDate, LocalDate endDate) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            String dateRange = startDate.format(DateTimeFormatter.ISO_DATE) + " to " + endDate.format(DateTimeFormatter.ISO_DATE);

            // ---- Styles ----
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font whiteFont = workbook.createFont();
            whiteFont.setColor(IndexedColors.WHITE.getIndex());
            whiteFont.setBold(true);
            headerStyle.setFont(whiteFont);

            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("₹#,##0.00"));

            // ---- Sheet 1: Summary ----
            Sheet summarySheet = workbook.createSheet("Sales Summary");
            int row = 0;

            Row titleRow = summarySheet.createRow(row++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("DrinkMart Sales Report");
            titleCell.setCellStyle(titleStyle);
            summarySheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row dateRow = summarySheet.createRow(row++);
            dateRow.createCell(0).setCellValue("Period: " + dateRange);
            row++;

            SalesDashboardResponse dashboard = analyticsService.getSalesDashboard(startDate, endDate);

            String[][] summaryData = {
                    {"Total Sales Today", String.valueOf(dashboard.getTotalSalesToday())},
                    {"Total Sales This Week", String.valueOf(dashboard.getTotalSalesThisWeek())},
                    {"Total Sales This Month", String.valueOf(dashboard.getTotalSalesThisMonth())},
                    {"Total Collection", String.valueOf(dashboard.getTotalCollection())},
                    {"Online Collection", String.valueOf(dashboard.getTotalOnlineCollection())},
                    {"Cash Collection", String.valueOf(dashboard.getTotalCashCollection())},
                    {"Total Profit", String.valueOf(dashboard.getTotalProfit())},
                    {"Total Orders", String.valueOf(dashboard.getTotalOrders())},
                    {"Completed Orders", String.valueOf(dashboard.getCompletedOrders())},
                    {"Pending Orders", String.valueOf(dashboard.getPendingOrders())},
                    {"Cancelled Orders", String.valueOf(dashboard.getCancelledOrders())}
            };

            Row headerRow = summarySheet.createRow(row++);
            createStyledCell(headerRow, 0, "Metric", headerStyle);
            createStyledCell(headerRow, 1, "Value", headerStyle);

            for (String[] data : summaryData) {
                Row r = summarySheet.createRow(row++);
                r.createCell(0).setCellValue(data[0]);
                r.createCell(1).setCellValue(data[1]);
            }

            summarySheet.autoSizeColumn(0);
            summarySheet.autoSizeColumn(1);

            // ---- Sheet 2: Product-wise Sales ----
            Sheet productSheet = workbook.createSheet("Product Sales");
            row = 0;

            Row prodHeader = productSheet.createRow(row++);
            String[] prodHeaders = {"Product ID", "Product Name", "Category", "Qty Sold", "Unit Price", "Total Revenue", "Cost Price", "Profit"};
            for (int i = 0; i < prodHeaders.length; i++) {
                createStyledCell(prodHeader, i, prodHeaders[i], headerStyle);
            }

            List<ItemWiseSalesResponse> itemSales = analyticsService.getItemWiseSales(startDate, endDate);
            for (ItemWiseSalesResponse item : itemSales) {
                Row r = productSheet.createRow(row++);
                r.createCell(0).setCellValue(item.getProductId());
                r.createCell(1).setCellValue(item.getProductName());
                r.createCell(2).setCellValue(item.getCategoryName());
                r.createCell(3).setCellValue(item.getQuantitySold());
                r.createCell(4).setCellValue(item.getUnitPrice().doubleValue());
                r.createCell(5).setCellValue(item.getTotalRevenue().doubleValue());
                r.createCell(6).setCellValue(item.getCostPrice().doubleValue());
                r.createCell(7).setCellValue(item.getProfit().doubleValue());
            }

            for (int i = 0; i < prodHeaders.length; i++) {
                productSheet.autoSizeColumn(i);
            }

            // ---- Sheet 3: Payment Summary ----
            Sheet paymentSheet = workbook.createSheet("Payment Summary");
            row = 0;

            Row payHeader = paymentSheet.createRow(row++);
            createStyledCell(payHeader, 0, "Payment Method", headerStyle);
            createStyledCell(payHeader, 1, "Amount", headerStyle);

            PaymentAnalyticsResponse payments = analyticsService.getPaymentAnalytics(startDate, endDate);
            if (payments.getPaymentMethodBreakdown() != null) {
                for (var entry : payments.getPaymentMethodBreakdown().entrySet()) {
                    Row r = paymentSheet.createRow(row++);
                    r.createCell(0).setCellValue(entry.getKey());
                    r.createCell(1).setCellValue(entry.getValue().doubleValue());
                }
            }

            paymentSheet.autoSizeColumn(0);
            paymentSheet.autoSizeColumn(1);

            // Write to byte array
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ==================== PDF Export ====================

    public byte[] exportPdfReport(LocalDate startDate, LocalDate endDate) {
        // Build a clean text-based PDF using simple formatting
        // Using iText 7 for PDF generation
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            com.itextpdf.kernel.pdf.PdfWriter writer = new com.itextpdf.kernel.pdf.PdfWriter(out);
            com.itextpdf.kernel.pdf.PdfDocument pdf = new com.itextpdf.kernel.pdf.PdfDocument(writer);
            com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdf, com.itextpdf.kernel.geom.PageSize.A4);
            document.setMargins(36, 36, 36, 36);

            String dateRange = startDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) +
                    " to " + endDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));

            // Title
            document.add(new com.itextpdf.layout.element.Paragraph("DrinkMart Sales Report")
                    .setFontSize(22).setBold()
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 150, 80)));
            document.add(new com.itextpdf.layout.element.Paragraph("Period: " + dateRange)
                    .setFontSize(12).setFontColor(com.itextpdf.kernel.colors.ColorConstants.GRAY));
            document.add(new com.itextpdf.layout.element.Paragraph("Generated: " +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                    .setFontSize(10).setFontColor(com.itextpdf.kernel.colors.ColorConstants.GRAY));
            document.add(new com.itextpdf.layout.element.Paragraph("\n"));

            // Sales Summary Section
            SalesDashboardResponse dashboard = analyticsService.getSalesDashboard(startDate, endDate);

            document.add(new com.itextpdf.layout.element.Paragraph("Sales Summary")
                    .setFontSize(16).setBold()
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 100, 60)));

            com.itextpdf.layout.element.Table summaryTable = new com.itextpdf.layout.element.Table(2);
            summaryTable.setWidth(com.itextpdf.layout.properties.UnitValue.createPercentValue(60));
            addPdfTableRow(summaryTable, "Total Collection", "₹" + dashboard.getTotalCollection());
            addPdfTableRow(summaryTable, "Online Collection", "₹" + dashboard.getTotalOnlineCollection());
            addPdfTableRow(summaryTable, "Cash Collection", "₹" + dashboard.getTotalCashCollection());
            addPdfTableRow(summaryTable, "Total Profit", "₹" + dashboard.getTotalProfit());
            addPdfTableRow(summaryTable, "Total Orders", String.valueOf(dashboard.getTotalOrders()));
            addPdfTableRow(summaryTable, "Completed", String.valueOf(dashboard.getCompletedOrders()));
            addPdfTableRow(summaryTable, "Pending", String.valueOf(dashboard.getPendingOrders()));
            addPdfTableRow(summaryTable, "Cancelled", String.valueOf(dashboard.getCancelledOrders()));
            document.add(summaryTable);
            document.add(new com.itextpdf.layout.element.Paragraph("\n"));

            // Product-wise Sales
            document.add(new com.itextpdf.layout.element.Paragraph("Product-Wise Sales")
                    .setFontSize(16).setBold()
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 100, 60)));

            List<ItemWiseSalesResponse> items = analyticsService.getItemWiseSales(startDate, endDate);

            com.itextpdf.layout.element.Table productTable = new com.itextpdf.layout.element.Table(new float[]{3, 2, 1, 2, 2});
            productTable.setWidth(com.itextpdf.layout.properties.UnitValue.createPercentValue(100));

            // Header row
            String[] headers = {"Product", "Category", "Qty", "Revenue", "Profit"};
            for (String h : headers) {
                productTable.addHeaderCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph(h).setBold().setFontSize(10))
                        .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 150, 80))
                        .setFontColor(com.itextpdf.kernel.colors.ColorConstants.WHITE));
            }

            for (ItemWiseSalesResponse item : items) {
                productTable.addCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph(item.getProductName()).setFontSize(9)));
                productTable.addCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph(item.getCategoryName()).setFontSize(9)));
                productTable.addCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph(String.valueOf(item.getQuantitySold())).setFontSize(9)));
                productTable.addCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph("₹" + item.getTotalRevenue()).setFontSize(9)));
                productTable.addCell(new com.itextpdf.layout.element.Cell()
                        .add(new com.itextpdf.layout.element.Paragraph("₹" + item.getProfit()).setFontSize(9)));
            }
            document.add(productTable);

            // Payment Summary
            document.add(new com.itextpdf.layout.element.Paragraph("\n"));
            document.add(new com.itextpdf.layout.element.Paragraph("Payment Summary")
                    .setFontSize(16).setBold()
                    .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(0, 100, 60)));

            PaymentAnalyticsResponse payments = analyticsService.getPaymentAnalytics(startDate, endDate);
            com.itextpdf.layout.element.Table payTable = new com.itextpdf.layout.element.Table(2);
            payTable.setWidth(com.itextpdf.layout.properties.UnitValue.createPercentValue(50));
            if (payments.getPaymentMethodBreakdown() != null) {
                for (var entry : payments.getPaymentMethodBreakdown().entrySet()) {
                    addPdfTableRow(payTable, entry.getKey(), "₹" + entry.getValue());
                }
            }
            document.add(payTable);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate PDF report", e);
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        }
    }

    // ==================== Helpers ====================

    private void addPdfTableRow(com.itextpdf.layout.element.Table table, String label, String value) {
        table.addCell(new com.itextpdf.layout.element.Cell()
                .add(new com.itextpdf.layout.element.Paragraph(label).setFontSize(10)));
        table.addCell(new com.itextpdf.layout.element.Cell()
                .add(new com.itextpdf.layout.element.Paragraph(value).setFontSize(10).setBold()));
    }

    private void createStyledCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
