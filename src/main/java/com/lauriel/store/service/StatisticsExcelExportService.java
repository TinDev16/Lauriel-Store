package com.lauriel.store.service;

import com.lauriel.store.dto.statistics.StatisticsReport;
import com.lauriel.store.entity.enums.OrderStatus;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class StatisticsExcelExportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void exportDashboard(DashboardStatisticsExport dashboard, OutputStream outputStream) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Styles styles = createStyles(workbook);
            for (var table : dashboard.tables()) {
                Sheet sheet = workbook.createSheet(table.title());
                sheet.createRow(0).createCell(0).setCellValue(table.title());
                sheet.getRow(0).getCell(0).setCellStyle(styles.title);
                sheet.createRow(1).createCell(0).setCellValue(table.filter());
                int headerIndex = 3;
                if (sheet == workbook.getSheetAt(0) && dashboard.lastYear() != null) {
                    var lastYear = dashboard.lastYear();
                    Row summary = sheet.createRow(2);
                    summary.createCell(0).setCellValue("Một năm qua · " + DashboardStatisticsExport.date(lastYear.fromDate())
                        + " – " + DashboardStatisticsExport.date(lastYear.toDate()));
                    summary.createCell(1).setCellValue("Tổng thu");
                    writeDashboardCell(summary.createCell(2), DashboardStatisticsExport.Cell.amount(lastYear.revenue()), styles);
                    summary.createCell(3).setCellValue("Tổng chi");
                    writeDashboardCell(summary.createCell(4), DashboardStatisticsExport.Cell.amount(lastYear.expense()), styles);
                }
                var headers = sheet.createRow(headerIndex);
                int columnCount = 0;
                for (String column : table.columns()) {
                    var header = headers.createCell(columnCount++);
                    header.setCellValue(column);
                    header.setCellStyle(styles.header);
                    if (hasCountColumn(table, column)) {
                        var countHeader = headers.createCell(columnCount++);
                        countHeader.setCellValue(column + " · " + table.countLabel());
                        countHeader.setCellStyle(styles.header);
                    }
                }
                int rowIndex = headerIndex + 1;
                for (var cells : table.rows()) {
                    writeDashboardRow(sheet.createRow(rowIndex++), table, cells, styles, false);
                }
                int lastDataRow = rowIndex - 1;
                if (table.rows().isEmpty()) {
                    Row empty = sheet.createRow(rowIndex++);
                    for (int i = 0; i < columnCount; i++) empty.createCell(i).setCellStyle(styles.dataLeft);
                    empty.getCell(0).setCellValue("Không có dữ liệu");
                }
                if (!table.total().isEmpty()) writeDashboardRow(sheet.createRow(rowIndex), table, table.total(), styles, true);
                sheet.setAutoFilter(new CellRangeAddress(headerIndex, lastDataRow, 0, columnCount - 1));
                sheet.createFreezePane(0, headerIndex + 1);
                for (int i = 0; i < columnCount; i++) {
                    sheet.autoSizeColumn(i);
                    sheet.setColumnWidth(i, Math.min(10000, sheet.getColumnWidth(i) + 512));
                }
            }
            workbook.write(outputStream);
        }
    }

    private boolean hasCountColumn(DashboardStatisticsExport.Table table, String column) {
        return !table.countLabel().isBlank() && !column.equals("STT")
            && !column.startsWith("Mã ") && !column.equals(table.title()) && !column.equals("Danh mục");
    }

    private void writeDashboardRow(Row row, DashboardStatisticsExport.Table table,
                                   List<DashboardStatisticsExport.Cell> values, Styles styles, boolean total) {
        int columnIndex = 0;
        for (int i = 0; i < values.size(); i++) {
            var value = values.get(i);
            Cell cell = row.createCell(columnIndex++);
            writeDashboardCell(cell, value, styles);
            if (total) cell.setCellStyle(value.amount() != null ? styles.currencyBold
                : value.number() != null ? styles.dataNumberBold : styles.dataLeftBold);
            if (hasCountColumn(table, table.columns().get(i)) && value.number() != null) {
                Cell count = row.createCell(columnIndex++);
                count.setCellValue(value.number());
                count.setCellStyle(total ? styles.dataNumberBold : styles.dataNumber);
            }
        }
    }

    private void writeDashboardCell(Cell cell, DashboardStatisticsExport.Cell value, Styles styles) {
        if (value.amount() != null) {
            cell.setCellValue(value.amount().doubleValue());
            cell.setCellStyle(styles.currency);
        } else if (value.number() != null) {
            cell.setCellValue(value.number());
            cell.setCellStyle(styles.dataNumber);
        } else {
            cell.setCellValue(value.label());
            cell.setCellStyle(styles.dataLeft);
        }
    }

    public void exportReport(StatisticsReport report, String section, OutputStream outputStream) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Styles styles = createStyles(workbook);

            String sec = section != null ? section.toLowerCase() : "overview";

            if ("overview".equals(sec)) {
                // Write 8 legacy sheets for backwards compatibility and overview export
                writeOverviewSheet(workbook, styles, report);
                writeRevenueSheet(workbook, styles, report);
                writeOrderStatisticsSheet(workbook, styles, report);
                writeProductStatisticsSheet(workbook, styles, report);
                writeInventorySheet(workbook, styles, report);
                writePurchaseSheet(workbook, styles, report);
                writeCustomerStatisticsSheet(workbook, styles, report);
                writePromotionStatisticsSheet(workbook, styles, report);
                writeStaffActivitySheet(workbook, styles, report);
            } else {
                // Unified 4-sheet Executive Report
                // If a specific section is chosen, write that sheet first
                if ("date-range".equals(sec)) {
                    writeDateRangeInvoiceSheet(workbook, styles, report);
                } else if ("profit-loss".equals(sec) || "sales".equals(sec)) {
                    writeProfitLossSheet(workbook, styles, report);
                } else if ("customers".equals(sec)) {
                    writeCustomerInvoiceSheet(workbook, styles, report);
                } else if ("products-quarter".equals(sec) || "products".equals(sec)) {
                    writeProductQuarterSheet(workbook, styles, report);
                }

                // Write remaining of the 4 requested sheets if not already written first
                if (!"date-range".equals(sec)) {
                    writeDateRangeInvoiceSheet(workbook, styles, report);
                }
                if (!"profit-loss".equals(sec) && !"sales".equals(sec)) {
                    writeProfitLossSheet(workbook, styles, report);
                }
                if (!"customers".equals(sec)) {
                    writeCustomerInvoiceSheet(workbook, styles, report);
                }
                if (!"products-quarter".equals(sec) && !"products".equals(sec)) {
                    writeProductQuarterSheet(workbook, styles, report);
                }
                writeStaffActivitySheet(workbook, styles, report);
            }

            workbook.setSelectedTab(0);
            workbook.setActiveSheet(0);

            workbook.write(outputStream);
        }
    }

    // -------------------------------------------------------------
    // Sheet: Hóa đơn từ ngày A đến ngày B
    // -------------------------------------------------------------
    private void writeDateRangeInvoiceSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("HoaDon_KhoangNgay");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "BẢNG THỐNG KÊ TỔNG TIỀN HÓA ĐƠN TỪ NGÀY A ĐẾN B", report);

        // Section 1: Tổng hợp theo ngày (Thu - Chi - Lợi nhuận)
        Row secRow1 = sheet.createRow(3);
        Cell secCell1 = secRow1.createCell(0);
        secCell1.setCellValue("1. TỔNG HỢP THEO NGÀY (THU - CHI - LỢI NHUẬN)");
        secCell1.setCellStyle(styles.dataLeftBold);

        String[] dailyHeaders = { "Ngày", "Tổng thu (Doanh thu)", "Tổng chi (Tiền nhập)", "Lợi nhuận" };
        createHeaders(sheet, styles, dailyHeaders, 4);

        int r = 5;
        BigDecimal sumRevenue = BigDecimal.ZERO;
        BigDecimal sumExpense = BigDecimal.ZERO;
        BigDecimal sumProfit = BigDecimal.ZERO;

        if (report.dailyInvoices() != null) {
            for (StatisticsReport.DailyInvoiceSummary row : report.dailyInvoices()) {
                Row excelRow = sheet.createRow(r++);
                excelRow.setHeightInPoints(20);

                Cell c0 = excelRow.createCell(0);
                c0.setCellValue(row.date() != null ? row.date().format(DATE_FORMATTER) : "—");
                c0.setCellStyle(styles.dataCenter);

                Cell c1 = excelRow.createCell(1);
                c1.setCellValue(row.finalAmount() != null ? row.finalAmount().doubleValue() : 0.0);
                c1.setCellStyle(styles.currency);

                Cell c2 = excelRow.createCell(2);
                c2.setCellValue(row.expense() != null ? row.expense().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);

                Cell c3 = excelRow.createCell(3);
                c3.setCellValue(row.profit() != null ? row.profit().doubleValue() : 0.0);
                c3.setCellStyle(styles.currencyBold);

                if (row.finalAmount() != null) sumRevenue = sumRevenue.add(row.finalAmount());
                if (row.expense() != null) sumExpense = sumExpense.add(row.expense());
                if (row.profit() != null) sumProfit = sumProfit.add(row.profit());
            }
        }

        // Dòng tổng cộng
        Row totRow = sheet.createRow(r++);
        totRow.setHeightInPoints(22);
        Cell tc0 = totRow.createCell(0);
        tc0.setCellValue("TỔNG CỘNG");
        tc0.setCellStyle(styles.dataLeftBold);

        Cell tc1 = totRow.createCell(1);
        tc1.setCellValue(sumRevenue.doubleValue());
        tc1.setCellStyle(styles.currencyBold);

        Cell tc2 = totRow.createCell(2);
        tc2.setCellValue(sumExpense.doubleValue());
        tc2.setCellStyle(styles.currencyBold);

        Cell tc3 = totRow.createCell(3);
        tc3.setCellValue(sumProfit.doubleValue());
        tc3.setCellStyle(styles.currencyBold);

        // Section 2: Danh sách chi tiết các hóa đơn
        r += 2;
        Row secRow2 = sheet.createRow(r++);
        Cell secCell2 = secRow2.createCell(0);
        secCell2.setCellValue("2. DANH SÁCH CHI TIẾT HÓA ĐƠN");
        secCell2.setCellStyle(styles.dataLeftBold);

        String[] detailHeaders = { "Mã HĐ", "Thời gian đặt", "Mã KH", "Khách hàng", "Số điện thoại", "Kênh bán", "NV xác nhận", "Trạng thái", "Tiền hàng", "Giảm giá", "Phí ship", "Tổng thanh toán" };
        createHeaders(sheet, styles, detailHeaders, r++);

        if (report.invoiceList() != null) {
            for (StatisticsReport.InvoiceRecord inv : report.invoiceList()) {
                Row excelRow = sheet.createRow(r++);
                excelRow.setHeightInPoints(20);

                Cell c0 = excelRow.createCell(0);
                c0.setCellValue("#" + inv.orderId());
                c0.setCellStyle(styles.dataCenter);

                Cell c1 = excelRow.createCell(1);
                c1.setCellValue(inv.createdAt() != null ? inv.createdAt().format(DATE_TIME_FORMATTER) : "—");
                c1.setCellStyle(styles.dataCenter);

                Cell c2 = excelRow.createCell(2);
                c2.setCellValue(inv.customerId() != null ? "#" + inv.customerId() : "—");
                c2.setCellStyle(styles.dataCenter);

                Cell c3 = excelRow.createCell(3);
                c3.setCellValue(inv.customerName() != null ? inv.customerName() : "—");
                c3.setCellStyle(styles.dataLeft);

                Cell c4 = excelRow.createCell(4);
                c4.setCellValue(inv.phone() != null ? inv.phone() : "—");
                c4.setCellStyle(styles.dataCenter);

                Cell c5 = excelRow.createCell(5);
                c5.setCellValue(inv.salesChannel() != null ? inv.salesChannel().name() : "MOBILE");
                c5.setCellStyle(styles.dataCenter);

                Cell c6 = excelRow.createCell(6);
                c6.setCellValue(inv.confirmedByName() != null ? inv.confirmedByName() : "—");
                c6.setCellStyle(styles.dataLeft);

                Cell c7 = excelRow.createCell(7);
                c7.setCellValue(formatOrderStatus(inv.status()));
                c7.setCellStyle(styles.dataCenter);

                Cell c8 = excelRow.createCell(8);
                c8.setCellValue(inv.totalAmount() != null ? inv.totalAmount().doubleValue() : 0.0);
                c8.setCellStyle(styles.currency);

                BigDecimal totalDisc = (inv.discountAmount() != null ? inv.discountAmount() : BigDecimal.ZERO)
                    .add(inv.orderPromotionDiscount() != null ? inv.orderPromotionDiscount() : BigDecimal.ZERO);
                Cell c9 = excelRow.createCell(9);
                c9.setCellValue(totalDisc.doubleValue());
                c9.setCellStyle(styles.currency);

                Cell c10 = excelRow.createCell(10);
                c10.setCellValue(inv.shippingFee() != null ? inv.shippingFee().doubleValue() : 0.0);
                c10.setCellStyle(styles.currency);

                Cell c11 = excelRow.createCell(11);
                c11.setCellValue(inv.finalAmount() != null ? inv.finalAmount().doubleValue() : 0.0);
                c11.setCellStyle(styles.currencyBold);
            }
        }

        finalizeSheet(sheet, detailHeaders.length, r);
    }

    private void writeStaffActivitySheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("HoatDong_NhanVien");
        sheet.setDisplayGridlines(true);
        createSheetTitle(sheet, styles, "THỐNG KÊ NHÂN VIÊN XÁC NHẬN ĐƠN & NHẬP KHO", report);
        int r = 3;
        String[] headers = {
            "STT", "Tên nhân viên", "Tài khoản", "Vai trò",
            "Đơn đã xác nhận", "Giá trị đơn xác nhận",
            "Phiếu nhập hoàn tất", "SL hàng nhập", "Giá trị nhập kho"
        };
        createHeaders(sheet, styles, headers, r++);
        if (report.staffActivities() != null) {
            int idx = 1;
            for (StatisticsReport.StaffActivity st : report.staffActivities()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);
                Cell c0 = row.createCell(0);
                c0.setCellValue(idx++);
                c0.setCellStyle(styles.dataCenter);

                Cell c1 = row.createCell(1);
                c1.setCellValue(st.staffName() != null ? st.staffName() : "—");
                c1.setCellStyle(styles.dataLeft);

                Cell c2 = row.createCell(2);
                c2.setCellValue(st.username() != null ? st.username() : "—");
                c2.setCellStyle(styles.dataCenter);

                Cell c3 = row.createCell(3);
                c3.setCellValue(st.roleName() != null ? st.roleName() : "—");
                c3.setCellStyle(styles.dataCenter);

                Cell c4 = row.createCell(4);
                c4.setCellValue(st.confirmedOrders());
                c4.setCellStyle(styles.dataCenter);

                Cell c5 = row.createCell(5);
                c5.setCellValue(st.confirmedOrderAmount() != null ? st.confirmedOrderAmount().doubleValue() : 0.0);
                c5.setCellStyle(styles.currency);

                Cell c6 = row.createCell(6);
                c6.setCellValue(st.completedReceipts());
                c6.setCellStyle(styles.dataCenter);

                Cell c7 = row.createCell(7);
                c7.setCellValue(st.importedQuantity());
                c7.setCellStyle(styles.dataCenter);

                Cell c8 = row.createCell(8);
                c8.setCellValue(st.completedReceiptAmount() != null ? st.completedReceiptAmount().doubleValue() : 0.0);
                c8.setCellStyle(styles.currencyBold);
            }
        }
        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet: Thu - Chi - Lợi Nhuận theo Tháng / Quý / Năm
    // -------------------------------------------------------------
    private void writeProfitLossSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("ThuChi_LoiNhuan");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "BÁO CÁO TỔNG THU - TỔNG CHI - LỢI NHUẬN (NĂM " + (report.selectedYear() != null ? report.selectedYear() : "") + ")", report);

        String[] headers = { "Kỳ báo cáo", "Số đơn bán hoàn tất", "Tổng thu (Doanh thu)", "Số phiếu nhập hoàn tất", "Tổng chi (Tiền nhập)", "Lợi nhuận (Thu - Chi)", "Tỷ suất lợi nhuận (%)" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        if (report.periodFinancials() != null) {
            for (StatisticsReport.PeriodFinancialSummary item : report.periodFinancials()) {
                Row row = sheet.createRow(r++);
                boolean isTotal = "TOTAL".equals(item.periodKey());
                row.setHeightInPoints(isTotal ? 24 : 20);

                Cell c0 = row.createCell(0);
                c0.setCellValue(item.periodLabel());
                c0.setCellStyle(isTotal ? styles.dataLeftBold : styles.dataLeft);

                Cell c1 = row.createCell(1);
                c1.setCellValue(item.orderCount());
                c1.setCellStyle(isTotal ? styles.dataNumberBold : styles.dataNumber);

                Cell c2 = row.createCell(2);
                c2.setCellValue(item.revenue() != null ? item.revenue().doubleValue() : 0.0);
                c2.setCellStyle(isTotal ? styles.currencyBold : styles.currency);

                Cell c3 = row.createCell(3);
                c3.setCellValue(item.receiptCount());
                c3.setCellStyle(isTotal ? styles.dataNumberBold : styles.dataNumber);

                Cell c4 = row.createCell(4);
                c4.setCellValue(item.expense() != null ? item.expense().doubleValue() : 0.0);
                c4.setCellStyle(isTotal ? styles.currencyBold : styles.currency);

                Cell c5 = row.createCell(5);
                c5.setCellValue(item.profit() != null ? item.profit().doubleValue() : 0.0);
                c5.setCellStyle(styles.currencyBold);

                Cell c6 = row.createCell(6);
                if (item.profitMargin() != null) {
                    c6.setCellValue(item.profitMargin().doubleValue() / 100.0);
                    c6.setCellStyle(styles.percentage);
                } else {
                    c6.setCellValue(0.0);
                    c6.setCellStyle(styles.percentage);
                }
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet: Thống kê hóa đơn theo Khách hàng
    // -------------------------------------------------------------
    private void writeCustomerInvoiceSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("Theo_KhachHang");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "BẢNG THỐNG KÊ TỔNG TIỀN HÓA ĐƠN THEO KHÁCH HÀNG", report);

        String[] headers = { "STT", "Mã KH", "Tên khách hàng", "Số điện thoại", "Email", "Tổng đơn", "Đơn đã giao", "Đơn đã hủy", "Tổng tiền hóa đơn (Đã chi)", "Trung bình / đơn" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        int idx = 1;
        long sumTotalOrders = 0;
        long sumDelivered = 0;
        long sumCancelled = 0;
        BigDecimal sumSpent = BigDecimal.ZERO;

        if (report.customerSpending() != null) {
            for (StatisticsReport.CustomerSpendingSummary c : report.customerSpending()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                Cell c0 = row.createCell(0);
                c0.setCellValue(idx++);
                c0.setCellStyle(styles.dataCenter);

                Cell c1 = row.createCell(1);
                c1.setCellValue("#" + c.customerId());
                c1.setCellStyle(styles.dataCenter);

                Cell c2 = row.createCell(2);
                c2.setCellValue(c.customerName() != null ? c.customerName() : "—");
                c2.setCellStyle(styles.dataLeft);

                Cell c3 = row.createCell(3);
                c3.setCellValue(c.phone() != null ? c.phone() : "—");
                c3.setCellStyle(styles.dataCenter);

                Cell c4 = row.createCell(4);
                c4.setCellValue(c.email() != null ? c.email() : "—");
                c4.setCellStyle(styles.dataLeft);

                Cell c5 = row.createCell(5);
                c5.setCellValue(c.totalOrders());
                c5.setCellStyle(styles.dataNumber);

                Cell c6 = row.createCell(6);
                c6.setCellValue(c.deliveredOrders());
                c6.setCellStyle(styles.dataNumber);

                Cell c7 = row.createCell(7);
                c7.setCellValue(c.cancelledOrders());
                c7.setCellStyle(styles.dataNumber);

                Cell c8 = row.createCell(8);
                c8.setCellValue(c.totalSpent() != null ? c.totalSpent().doubleValue() : 0.0);
                c8.setCellStyle(styles.currencyBold);

                Cell c9 = row.createCell(9);
                c9.setCellValue(c.averageOrderValue() != null ? c.averageOrderValue().doubleValue() : 0.0);
                c9.setCellStyle(styles.currency);

                sumTotalOrders += c.totalOrders();
                sumDelivered += c.deliveredOrders();
                sumCancelled += c.cancelledOrders();
                if (c.totalSpent() != null) sumSpent = sumSpent.add(c.totalSpent());
            }
        }

        // Total row
        Row totRow = sheet.createRow(r++);
        totRow.setHeightInPoints(24);
        Cell t0 = totRow.createCell(0);
        t0.setCellValue("TỔNG");
        t0.setCellStyle(styles.dataCenter);

        Cell t1 = totRow.createCell(1);
        t1.setCellValue("");
        t1.setCellStyle(styles.dataCenter);

        Cell t2 = totRow.createCell(2);
        t2.setCellValue("TỔNG CỘNG TOÀN BỘ KHÁCH HÀNG");
        t2.setCellStyle(styles.dataLeftBold);

        Cell t3 = totRow.createCell(3);
        t3.setCellValue("");
        t3.setCellStyle(styles.dataCenter);

        Cell t4 = totRow.createCell(4);
        t4.setCellValue("");
        t4.setCellStyle(styles.dataCenter);

        Cell t5 = totRow.createCell(5);
        t5.setCellValue(sumTotalOrders);
        t5.setCellStyle(styles.dataNumberBold);

        Cell t6 = totRow.createCell(6);
        t6.setCellValue(sumDelivered);
        t6.setCellStyle(styles.dataNumberBold);

        Cell t7 = totRow.createCell(7);
        t7.setCellValue(sumCancelled);
        t7.setCellStyle(styles.dataNumberBold);

        Cell t8 = totRow.createCell(8);
        t8.setCellValue(sumSpent.doubleValue());
        t8.setCellStyle(styles.currencyBold);

        Cell t9 = totRow.createCell(9);
        BigDecimal avgAll = sumDelivered > 0 ? sumSpent.divide(BigDecimal.valueOf(sumDelivered), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        t9.setCellValue(avgAll.doubleValue());
        t9.setCellStyle(styles.currencyBold);

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet: Thống kê sản phẩm theo Quý (Ma trận Q1, Q2, Q3, Q4)
    // -------------------------------------------------------------
    private void writeProductQuarterSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("SanPham_TheoQuy");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "BẢNG THỐNG KÊ DOANH THU SẢN PHẨM THEO QUÝ (NĂM " + (report.selectedYear() != null ? report.selectedYear() : "") + ")", report);

        String[] headers = {
            "STT", "Mã SP", "Tên sản phẩm", "Danh mục",
            "Quý 1 (Doanh thu)", "Quý 1 (SL)",
            "Quý 2 (Doanh thu)", "Quý 2 (SL)",
            "Quý 3 (Doanh thu)", "Quý 3 (SL)",
            "Quý 4 (Doanh thu)", "Quý 4 (SL)",
            "Tổng Doanh Thu Cả Năm", "Tổng Số Lượng"
        };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        int idx = 1;
        if (report.productQuarterMatrix() != null) {
            for (StatisticsReport.ProductQuarterMatrix row : report.productQuarterMatrix()) {
                Row excelRow = sheet.createRow(r++);
                excelRow.setHeightInPoints(20);

                Cell c0 = excelRow.createCell(0);
                c0.setCellValue(idx++);
                c0.setCellStyle(styles.dataCenter);

                Cell c1 = excelRow.createCell(1);
                c1.setCellValue("#" + row.productId());
                c1.setCellStyle(styles.dataCenter);

                Cell c2 = excelRow.createCell(2);
                c2.setCellValue(row.productName() != null ? row.productName() : "—");
                c2.setCellStyle(styles.dataLeftBold);

                Cell c3 = excelRow.createCell(3);
                c3.setCellValue(row.categoryName() != null ? row.categoryName() : "Chưa phân loại");
                c3.setCellStyle(styles.dataLeft);

                Cell c4 = excelRow.createCell(4);
                c4.setCellValue(row.q1Revenue() != null ? row.q1Revenue().doubleValue() : 0.0);
                c4.setCellStyle(styles.currency);

                Cell c5 = excelRow.createCell(5);
                c5.setCellValue(row.q1Quantity());
                c5.setCellStyle(styles.dataNumber);

                Cell c6 = excelRow.createCell(6);
                c6.setCellValue(row.q2Revenue() != null ? row.q2Revenue().doubleValue() : 0.0);
                c6.setCellStyle(styles.currency);

                Cell c7 = excelRow.createCell(7);
                c7.setCellValue(row.q2Quantity());
                c7.setCellStyle(styles.dataNumber);

                Cell c8 = excelRow.createCell(8);
                c8.setCellValue(row.q3Revenue() != null ? row.q3Revenue().doubleValue() : 0.0);
                c8.setCellStyle(styles.currency);

                Cell c9 = excelRow.createCell(9);
                c9.setCellValue(row.q3Quantity());
                c9.setCellStyle(styles.dataNumber);

                Cell c10 = excelRow.createCell(10);
                c10.setCellValue(row.q4Revenue() != null ? row.q4Revenue().doubleValue() : 0.0);
                c10.setCellStyle(styles.currency);

                Cell c11 = excelRow.createCell(11);
                c11.setCellValue(row.q4Quantity());
                c11.setCellStyle(styles.dataNumber);

                Cell c12 = excelRow.createCell(12);
                c12.setCellValue(row.totalRevenue() != null ? row.totalRevenue().doubleValue() : 0.0);
                c12.setCellStyle(styles.currencyBold);

                Cell c13 = excelRow.createCell(13);
                c13.setCellValue(row.totalQuantity());
                c13.setCellStyle(styles.dataNumberBold);
            }
        }

        // Dòng tổng cộng
        StatisticsReport.ProductQuarterTotals tot = report.productQuarterTotals();
        if (tot != null) {
            Row totRow = sheet.createRow(r++);
            totRow.setHeightInPoints(24);

            Cell tc0 = totRow.createCell(0);
            tc0.setCellValue("TỔNG");
            tc0.setCellStyle(styles.dataCenter);

            Cell tc1 = totRow.createCell(1);
            tc1.setCellValue("");
            tc1.setCellStyle(styles.dataCenter);

            Cell tc2 = totRow.createCell(2);
            tc2.setCellValue("TỔNG CỘNG TOÀN CỬA HÀNG");
            tc2.setCellStyle(styles.dataLeftBold);

            Cell tc3 = totRow.createCell(3);
            tc3.setCellValue("");
            tc3.setCellStyle(styles.dataCenter);

            Cell tc4 = totRow.createCell(4);
            tc4.setCellValue(tot.q1Revenue() != null ? tot.q1Revenue().doubleValue() : 0.0);
            tc4.setCellStyle(styles.currencyBold);

            Cell tc5 = totRow.createCell(5);
            tc5.setCellValue(tot.q1Quantity());
            tc5.setCellStyle(styles.dataNumberBold);

            Cell tc6 = totRow.createCell(6);
            tc6.setCellValue(tot.q2Revenue() != null ? tot.q2Revenue().doubleValue() : 0.0);
            tc6.setCellStyle(styles.currencyBold);

            Cell tc7 = totRow.createCell(7);
            tc7.setCellValue(tot.q2Quantity());
            tc7.setCellStyle(styles.dataNumberBold);

            Cell tc8 = totRow.createCell(8);
            tc8.setCellValue(tot.q3Revenue() != null ? tot.q3Revenue().doubleValue() : 0.0);
            tc8.setCellStyle(styles.currencyBold);

            Cell tc9 = totRow.createCell(9);
            tc9.setCellValue(tot.q3Quantity());
            tc9.setCellStyle(styles.dataNumberBold);

            Cell tc10 = totRow.createCell(10);
            tc10.setCellValue(tot.q4Revenue() != null ? tot.q4Revenue().doubleValue() : 0.0);
            tc10.setCellStyle(styles.currencyBold);

            Cell tc11 = totRow.createCell(11);
            tc11.setCellValue(tot.q4Quantity());
            tc11.setCellStyle(styles.dataNumberBold);

            Cell tc12 = totRow.createCell(12);
            tc12.setCellValue(tot.totalRevenue() != null ? tot.totalRevenue().doubleValue() : 0.0);
            tc12.setCellStyle(styles.currencyBold);

            Cell tc13 = totRow.createCell(13);
            tc13.setCellValue(tot.totalQuantity());
            tc13.setCellStyle(styles.dataNumberBold);
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 1: Overview
    // -------------------------------------------------------------
    private void writeOverviewSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("Overview");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "TỔNG QUAN CHỈ SỐ KINH DOANH", report);

        String[] headers = { "Chỉ số kinh doanh", "Giá trị", "Ghi chú / Đơn vị" };
        createHeaders(sheet, styles, headers, 3);

        StatisticsReport.Kpis kpis = report.kpis();
        StatisticsReport.Sales sales = report.sales();

        Object[][] data = {
            { "Tổng doanh thu", kpis != null ? kpis.revenueAllTime() : BigDecimal.ZERO, "Doanh thu toàn thời gian (đã giao)", true, false },
            { "Doanh thu hôm nay", kpis != null ? kpis.revenueToday() : BigDecimal.ZERO, "Doanh thu ghi nhận trong ngày", true, false },
            { "Doanh thu tháng này", kpis != null ? kpis.revenueMonth() : BigDecimal.ZERO, "Doanh thu trong tháng hiện tại", true, false },
            { "Doanh thu năm nay", kpis != null ? kpis.revenueYear() : BigDecimal.ZERO, "Doanh thu trong năm hiện tại", true, false },
            { "Tổng đơn hàng", sales != null ? sales.totalOrders() : 0L, "Tổng đơn phát sinh trong kỳ", false, true },
            { "Đơn hàng đã giao", sales != null ? sales.delivered() : 0L, "Đơn hàng hoàn tất trong kỳ", false, true },
            { "Đơn hàng đã hủy", sales != null ? sales.cancelled() : 0L, "Đơn hàng hủy trong kỳ", false, true },
            { "Tổng khách hàng", kpis != null ? kpis.customers() : 0L, "Tổng số khách hàng đăng ký", false, true },
            { "Tổng sản phẩm đang bán", kpis != null ? kpis.activeProducts() : 0L, "Sản phẩm ở trạng thái hoạt động", false, true },
            { "Tổng tồn kho", kpis != null ? kpis.totalStock() : 0L, "Tổng số lượng sản phẩm trong kho", false, true }
        };

        int r = 4;
        for (Object[] rowData : data) {
            Row row = sheet.createRow(r++);
            row.setHeightInPoints(22);

            // 0: Chỉ số
            Cell c0 = row.createCell(0);
            c0.setCellValue((String) rowData[0]);
            c0.setCellStyle(styles.dataLeftBold);

            // 1: Giá trị
            Cell c1 = row.createCell(1);
            boolean isCurrency = (boolean) rowData[3];
            boolean isNumber = (boolean) rowData[4];

            if (isCurrency) {
                BigDecimal val = (BigDecimal) rowData[1];
                c1.setCellValue(val != null ? val.doubleValue() : 0.0);
                c1.setCellStyle(styles.currency);
            } else if (isNumber) {
                long val = (long) rowData[1];
                c1.setCellValue(val);
                c1.setCellStyle(styles.dataNumber);
            } else {
                c1.setCellValue(String.valueOf(rowData[1]));
                c1.setCellStyle(styles.dataCenter);
            }

            // 2: Ghi chú
            Cell c2 = row.createCell(2);
            c2.setCellValue((String) rowData[2]);
            c2.setCellStyle(styles.dataLeft);
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 2: Revenue
    // -------------------------------------------------------------
    private void writeRevenueSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("Revenue");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "BÁO CÁO DOANH THU THEO KỲ", report);

        String[] headers = { "Ngày", "Doanh thu", "Số lượng đơn hàng" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        if (report.revenue() != null) {
            for (StatisticsReport.RevenuePoint pt : report.revenue()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                // 0: Ngày
                Cell c0 = row.createCell(0);
                c0.setCellValue(pt.label());
                c0.setCellStyle(styles.dataCenter);

                // 1: Doanh thu
                Cell c1 = row.createCell(1);
                c1.setCellValue(pt.revenue() != null ? pt.revenue().doubleValue() : 0.0);
                c1.setCellStyle(styles.currency);

                // 2: Số lượng đơn hàng
                Cell c2 = row.createCell(2);
                c2.setCellValue(pt.orderCount());
                c2.setCellStyle(styles.dataNumber);
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 3: OrderStatistics
    // -------------------------------------------------------------
    private void writeOrderStatisticsSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("OrderStatistics");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "CƠ CẤU TRẠNG THÁI ĐƠN HÀNG", report);

        String[] headers = { "Trạng thái đơn", "Số lượng", "Tỷ lệ phần trăm" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        if (report.statuses() != null) {
            for (StatisticsReport.StatusPoint sp : report.statuses()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                // 0: Trạng thái đơn
                Cell c0 = row.createCell(0);
                c0.setCellValue(formatOrderStatus(sp.status()));
                c0.setCellStyle(styles.dataLeft);

                // 1: Số lượng
                Cell c1 = row.createCell(1);
                c1.setCellValue(sp.count());
                c1.setCellStyle(styles.dataNumber);

                // 2: Tỷ lệ phần trăm
                Cell c2 = row.createCell(2);
                if (sp.percentage() != null) {
                    c2.setCellValue(sp.percentage().doubleValue() / 100.0);
                    c2.setCellStyle(styles.percentage);
                } else {
                    c2.setCellValue(0.0);
                    c2.setCellStyle(styles.percentage);
                }
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 4: ProductStatistics
    // -------------------------------------------------------------
    private void writeProductStatisticsSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("ProductStatistics");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "THỐNG KÊ HIỆU QUẢ SẢN PHẨM", report);

        String[] headers = { "Sản phẩm", "Số lượng bán", "Doanh thu" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        List<StatisticsReport.TopProduct> products = report.topProducts() != null && !report.topProducts().isEmpty()
            ? report.topProducts()
            : report.topProductsByRevenue();

        if (products != null) {
            for (StatisticsReport.TopProduct tp : products) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                // 0: Sản phẩm
                Cell c0 = row.createCell(0);
                c0.setCellValue(tp.productName() != null ? tp.productName() : "—");
                c0.setCellStyle(styles.dataLeft);

                // 1: Số lượng bán
                Cell c1 = row.createCell(1);
                c1.setCellValue(tp.quantity());
                c1.setCellStyle(styles.dataNumber);

                // 2: Doanh thu
                Cell c2 = row.createCell(2);
                c2.setCellValue(tp.revenue() != null ? tp.revenue().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 5: Inventory
    // -------------------------------------------------------------
    private void writeInventorySheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("Inventory");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "CẢNH BÁO TỒN KHO THEO THUỘC TÍNH", report);

        String[] headers = { "Sản phẩm", "SKU", "Size", "Color", "Số lượng tồn" };
        createHeaders(sheet, styles, headers, 3);

        // Combine lowStock and topStock without duplicate variantIds
        Map<Long, StatisticsReport.StockVariant> variantMap = new LinkedHashMap<>();
        if (report.lowStock() != null) {
            for (StatisticsReport.StockVariant v : report.lowStock()) {
                variantMap.put(v.variantId(), v);
            }
        }
        if (report.topStock() != null) {
            for (StatisticsReport.StockVariant v : report.topStock()) {
                variantMap.putIfAbsent(v.variantId(), v);
            }
        }

        int r = 4;
        for (StatisticsReport.StockVariant v : variantMap.values()) {
            Row row = sheet.createRow(r++);
            row.setHeightInPoints(20);

            // 0: Sản phẩm
            Cell c0 = row.createCell(0);
            c0.setCellValue(v.productName() != null ? v.productName() : "—");
            c0.setCellStyle(styles.dataLeft);

            // 1: SKU
            Cell c1 = row.createCell(1);
            c1.setCellValue(v.sku() != null ? v.sku() : "—");
            c1.setCellStyle(styles.dataLeft);

            // 2: Size
            Cell c2 = row.createCell(2);
            c2.setCellValue(v.size() != null ? v.size() : "—");
            c2.setCellStyle(styles.dataCenter);

            // 3: Color
            Cell c3 = row.createCell(3);
            c3.setCellValue(v.color() != null ? v.color() : "—");
            c3.setCellStyle(styles.dataCenter);

            // 4: Số lượng tồn
            Cell c4 = row.createCell(4);
            c4.setCellValue(v.quantity());
            c4.setCellStyle(styles.dataNumber);
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 6: Purchase
    // -------------------------------------------------------------
    private void writePurchaseSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("Purchase");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "THỐNG KÊ NHẬP HÀNG TỪ NHÀ CUNG CẤP", report);

        String[] headers = { "Nhà cung cấp", "Số phiếu nhập", "Giá trị nhập", "Số lượng nhập" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        if (report.topSuppliers() != null) {
            for (StatisticsReport.Supplier s : report.topSuppliers()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                // 0: Nhà cung cấp
                Cell c0 = row.createCell(0);
                c0.setCellValue(s.supplierName() != null ? s.supplierName() : "—");
                c0.setCellStyle(styles.dataLeft);

                // 1: Số phiếu nhập
                Cell c1 = row.createCell(1);
                c1.setCellValue(s.receiptCount());
                c1.setCellStyle(styles.dataNumber);

                // 2: Giá trị nhập
                Cell c2 = row.createCell(2);
                c2.setCellValue(s.purchaseAmount() != null ? s.purchaseAmount().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);

                // 3: Số lượng nhập
                Cell c3 = row.createCell(3);
                c3.setCellValue("—");
                c3.setCellStyle(styles.dataCenter);
            }
        }

        // Summary row for total purchases across period
        if (report.purchases() != null && report.purchases().receipts() > 0) {
            Row summaryRow = sheet.createRow(r++);
            summaryRow.setHeightInPoints(22);

            Cell sc0 = summaryRow.createCell(0);
            sc0.setCellValue("TỔNG CỘNG TOÀN KỲ");
            sc0.setCellStyle(styles.dataLeftBold);

            Cell sc1 = summaryRow.createCell(1);
            sc1.setCellValue(report.purchases().receipts());
            sc1.setCellStyle(styles.dataNumberBold);

            Cell sc2 = summaryRow.createCell(2);
            sc2.setCellValue(report.purchases().amount() != null ? report.purchases().amount().doubleValue() : 0.0);
            sc2.setCellStyle(styles.currencyBold);

            Cell sc3 = summaryRow.createCell(3);
            sc3.setCellValue(report.purchases().quantity());
            sc3.setCellStyle(styles.dataNumberBold);
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 7: CustomerStatistics
    // -------------------------------------------------------------
    private void writeCustomerStatisticsSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("CustomerStatistics");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "THỐNG KÊ CHI TIÊU KHÁCH HÀNG", report);

        String[] headers = { "Khách hàng", "Số đơn", "Tổng tiền đã chi" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;
        if (report.customerSpending() != null && !report.customerSpending().isEmpty()) {
            for (StatisticsReport.CustomerSpendingSummary c : report.customerSpending()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                // 0: Khách hàng
                Cell c0 = row.createCell(0);
                c0.setCellValue(c.customerName() != null ? c.customerName() : "—");
                c0.setCellStyle(styles.dataLeft);

                // 1: Số đơn (ưu tiên deliveredOrders hoặc totalOrders)
                Cell c1 = row.createCell(1);
                c1.setCellValue(c.deliveredOrders() > 0 ? c.deliveredOrders() : c.totalOrders());
                c1.setCellStyle(styles.dataNumber);

                // 2: Tổng tiền đã chi
                Cell c2 = row.createCell(2);
                c2.setCellValue(c.totalSpent() != null ? c.totalSpent().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        } else if (report.topCustomers() != null) {
            for (StatisticsReport.TopCustomer c : report.topCustomers()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                Cell c0 = row.createCell(0);
                c0.setCellValue(c.customerName() != null ? c.customerName() : "—");
                c0.setCellStyle(styles.dataLeft);

                Cell c1 = row.createCell(1);
                c1.setCellValue(c.orderCount());
                c1.setCellStyle(styles.dataNumber);

                Cell c2 = row.createCell(2);
                c2.setCellValue(c.totalSpent() != null ? c.totalSpent().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Sheet 8: PromotionStatistics
    // -------------------------------------------------------------
    private void writePromotionStatisticsSheet(Workbook workbook, Styles styles, StatisticsReport report) {
        Sheet sheet = workbook.createSheet("PromotionStatistics");
        sheet.setDisplayGridlines(true);

        createSheetTitle(sheet, styles, "HIỆU QUẢ VOUCHER VÀ CHƯƠNG TRÌNH KHUYẾN MÃI", report);

        String[] headers = { "Chương trình", "Số lượt sử dụng", "Số tiền giảm" };
        createHeaders(sheet, styles, headers, 3);

        int r = 4;

        // 1. Top Vouchers
        if (report.topVouchersByUses() != null) {
            for (StatisticsReport.Voucher v : report.topVouchersByUses()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                Cell c0 = row.createCell(0);
                c0.setCellValue("Voucher: " + (v.code() != null ? v.code() : "—"));
                c0.setCellStyle(styles.dataLeft);

                Cell c1 = row.createCell(1);
                c1.setCellValue(v.orderCount());
                c1.setCellStyle(styles.dataNumber);

                Cell c2 = row.createCell(2);
                c2.setCellValue(v.discount() != null ? v.discount().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        }

        // 2. Top Order Promotions
        if (report.topOrderPromotionsByUses() != null) {
            for (StatisticsReport.OrderPromotion op : report.topOrderPromotionsByUses()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                Cell c0 = row.createCell(0);
                c0.setCellValue("Ưu đãi đơn hàng: " + (op.promotionName() != null ? op.promotionName() : "—"));
                c0.setCellStyle(styles.dataLeft);

                Cell c1 = row.createCell(1);
                c1.setCellValue(op.orderCount());
                c1.setCellStyle(styles.dataNumber);

                Cell c2 = row.createCell(2);
                c2.setCellValue(op.discount() != null ? op.discount().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        }

        // 3. Top Promotion Products
        if (report.topPromotionProducts() != null) {
            for (StatisticsReport.PromotionProduct pp : report.topPromotionProducts()) {
                Row row = sheet.createRow(r++);
                row.setHeightInPoints(20);

                Cell c0 = row.createCell(0);
                c0.setCellValue("Khuyến mãi sản phẩm: " + (pp.productName() != null ? pp.productName() : "—"));
                c0.setCellStyle(styles.dataLeft);

                Cell c1 = row.createCell(1);
                c1.setCellValue(pp.quantity());
                c1.setCellStyle(styles.dataNumber);

                Cell c2 = row.createCell(2);
                c2.setCellValue(pp.discount() != null ? pp.discount().doubleValue() : 0.0);
                c2.setCellStyle(styles.currency);
            }
        }

        finalizeSheet(sheet, headers.length, r);
    }

    // -------------------------------------------------------------
    // Helper Layout & Styling Methods
    // -------------------------------------------------------------
    private void createSheetTitle(Sheet sheet, Styles styles, String title, StatisticsReport report) {
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(28);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);
        titleCell.setCellStyle(styles.title);

        Row subRow = sheet.createRow(1);
        subRow.setHeightInPoints(18);
        Cell subCell = subRow.createCell(0);

        String period = "Toàn thời gian";
        if (report.range() != null && report.range().fromDate() != null && report.range().toDate() != null) {
            period = report.range().fromDate().format(DATE_FORMATTER) + " – " + report.range().toDate().format(DATE_FORMATTER);
            if (report.range().preset() != null && !report.range().preset().isBlank()) {
                period += " (" + report.range().preset() + ")";
            }
        }

        subCell.setCellValue(
            "Thời gian xuất: " + LocalDateTime.now().format(DATE_TIME_FORMATTER) +
            " | Kỳ báo cáo: " + period
        );
        subCell.setCellStyle(styles.subtitle);
    }

    private void createHeaders(Sheet sheet, Styles styles, String[] headers, int rowIdx) {
        Row headerRow = sheet.createRow(rowIdx);
        headerRow.setHeightInPoints(26);
        for (int i = 0; i < headers.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(styles.header);
        }
    }

    private void finalizeSheet(Sheet sheet, int colCount, int lastDataRow) {
        sheet.createFreezePane(0, 4);
        int lastRow = Math.max(4, lastDataRow - 1);
        sheet.setAutoFilter(new CellRangeAddress(3, lastRow, 0, colCount - 1));

        for (int i = 0; i < colCount; i++) {
            sheet.autoSizeColumn(i);
            int width = sheet.getColumnWidth(i) + 1200;
            sheet.setColumnWidth(i, Math.min(Math.max(width, 3600), 15000));
        }
    }

    private String formatOrderStatus(OrderStatus status) {
        if (status == null) return "—";
        return switch (status) {
            case PENDING -> "Chờ xác nhận";
            case CONFIRMED -> "Đã xác nhận";
            case PROCESSING -> "Đang xử lý";
            case SHIPPING -> "Đang giao";
            case DELIVERED -> "Đã giao";
            case CANCELLED -> "Đã hủy";
            case RETURNED -> "Đã trả hàng";
        };
    }

    private Styles createStyles(Workbook workbook) {
        DataFormat dataFormat = workbook.createDataFormat();

        Font titleFont = workbook.createFont();
        titleFont.setFontName("Calibri");
        titleFont.setFontHeightInPoints((short) 16);
        titleFont.setBold(true);
        titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());

        CellStyle title = workbook.createCellStyle();
        title.setFont(titleFont);
        title.setAlignment(HorizontalAlignment.LEFT);
        title.setVerticalAlignment(VerticalAlignment.CENTER);

        Font subFont = workbook.createFont();
        subFont.setFontName("Calibri");
        subFont.setFontHeightInPoints((short) 10);
        subFont.setItalic(true);
        subFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());

        CellStyle subtitle = workbook.createCellStyle();
        subtitle.setFont(subFont);
        subtitle.setAlignment(HorizontalAlignment.LEFT);
        subtitle.setVerticalAlignment(VerticalAlignment.CENTER);

        Font headerFont = workbook.createFont();
        headerFont.setFontName("Calibri");
        headerFont.setFontHeightInPoints((short) 11);
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        CellStyle header = workbook.createCellStyle();
        header.setFont(headerFont);
        header.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        header.setAlignment(HorizontalAlignment.CENTER);
        header.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(header);

        Font dataFont = workbook.createFont();
        dataFont.setFontName("Calibri");
        dataFont.setFontHeightInPoints((short) 10);

        Font boldDataFont = workbook.createFont();
        boldDataFont.setFontName("Calibri");
        boldDataFont.setFontHeightInPoints((short) 10);
        boldDataFont.setBold(true);

        CellStyle dataLeft = workbook.createCellStyle();
        dataLeft.setFont(dataFont);
        dataLeft.setAlignment(HorizontalAlignment.LEFT);
        dataLeft.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(dataLeft);

        CellStyle dataLeftBold = workbook.createCellStyle();
        dataLeftBold.cloneStyleFrom(dataLeft);
        dataLeftBold.setFont(boldDataFont);

        CellStyle dataCenter = workbook.createCellStyle();
        dataCenter.cloneStyleFrom(dataLeft);
        dataCenter.setAlignment(HorizontalAlignment.CENTER);

        CellStyle currency = workbook.createCellStyle();
        currency.cloneStyleFrom(dataLeft);
        currency.setAlignment(HorizontalAlignment.RIGHT);
        currency.setDataFormat(dataFormat.getFormat("#,##0 \"₫\""));

        CellStyle currencyBold = workbook.createCellStyle();
        currencyBold.cloneStyleFrom(currency);
        currencyBold.setFont(boldDataFont);

        CellStyle dataNumber = workbook.createCellStyle();
        dataNumber.cloneStyleFrom(dataLeft);
        dataNumber.setAlignment(HorizontalAlignment.RIGHT);
        dataNumber.setDataFormat(dataFormat.getFormat("#,##0"));

        CellStyle dataNumberBold = workbook.createCellStyle();
        dataNumberBold.cloneStyleFrom(dataNumber);
        dataNumberBold.setFont(boldDataFont);

        CellStyle percentage = workbook.createCellStyle();
        percentage.cloneStyleFrom(dataLeft);
        percentage.setAlignment(HorizontalAlignment.RIGHT);
        percentage.setDataFormat(dataFormat.getFormat("0.00%"));

        return new Styles(
            title,
            subtitle,
            header,
            dataLeft,
            dataLeftBold,
            dataCenter,
            currency,
            currencyBold,
            dataNumber,
            dataNumberBold,
            percentage
        );
    }

    private void setBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
    }

    private record Styles(
        CellStyle title,
        CellStyle subtitle,
        CellStyle header,
        CellStyle dataLeft,
        CellStyle dataLeftBold,
        CellStyle dataCenter,
        CellStyle currency,
        CellStyle currencyBold,
        CellStyle dataNumber,
        CellStyle dataNumberBold,
        CellStyle percentage
    ) {}
}

