package com.lauriel.store.service;

import com.lauriel.store.dto.statistics.StatisticsReport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public record DashboardStatisticsExport(
    StatisticsService.LastYearSummary lastYear,
    List<Table> tables
) {
    public record Table(String title, String filter, List<String> columns, String countLabel,
                        List<List<Cell>> rows, List<Cell> total) {}

    public record Cell(String label, BigDecimal amount, Long number) {
        static Cell text(String value) { return new Cell(value == null ? "" : value, null, null); }
        static Cell amount(BigDecimal value) { return new Cell("", value, null); }
        static Cell number(long value) { return new Cell("", null, value); }
        static Cell amountAndCount(BigDecimal value, long count) { return new Cell("", value, count); }
    }

    public static DashboardStatisticsExport from(
        StatisticsReport report, StatisticsService.LastYearSummary lastYear,
        StatisticsService.CustomerSectionData customers, StatisticsService.ProductSectionData products,
        StatisticsService.StaffSectionData staff, String category
    ) {
        return new DashboardStatisticsExport(lastYear, List.of(
            financial(report), customers(customers), products(products, category), staff(staff)
        ));
    }

    private static Table financial(StatisticsReport report) {
        List<List<Cell>> rows = new ArrayList<>();
        List<Cell> total = List.of();
        if ("CUSTOM".equals(report.periodType())) {
            for (var row : report.dailyInvoices()) {
                rows.add(moneyRow(date(row.date()), row.finalAmount(), row.expense(), row.profit()));
            }
            if (!rows.isEmpty()) {
                var revenue = report.sales().revenue();
                var expense = report.purchases().amount();
                total = moneyRow("Tổng cộng", revenue, expense, revenue.subtract(expense));
            }
        } else {
            for (var row : report.periodFinancials()) {
                if ("TOTAL".equals(row.periodKey())) {
                    total = moneyRow("Tổng cộng", row.revenue(), row.expense(), row.profit());
                } else rows.add(moneyRow(row.periodLabel(), row.revenue(), row.expense(), row.profit()));
            }
        }
        return new Table("Tổng thu chi", period(report.range().fromDate(), report.range().toDate()),
            List.of("Thời gian", "Tổng thu", "Tổng chi", "Lợi nhuận"), "", rows, total);
    }

    private static List<Cell> moneyRow(String label, BigDecimal revenue, BigDecimal expense, BigDecimal profit) {
        return List.of(Cell.text(label), Cell.amount(revenue), Cell.amount(expense), Cell.amount(profit));
    }

    private static Table customers(StatisticsService.CustomerSectionData data) {
        var rows = data.singlePeriod() ? data.periodRows().stream().map(row -> single(
            row.customerId(), row.customerName(), null, row.deliveredOrders(), row.totalSpent())).toList()
            : data.monthMatrixMode() ? data.monthMatrix().stream().map(row -> matrix(
                row.customerId(), row.customerName(), null, row.monthRevenues(), row.monthOrders(),
                data.monthCount(), row.totalRevenue(), row.totalOrders())).toList()
            : data.matrix().stream().map(row -> matrix(row.customerId(), row.customerName(), null,
                new BigDecimal[]{row.q1Revenue(), row.q2Revenue(), row.q3Revenue(), row.q4Revenue()},
                new long[]{row.q1Orders(), row.q2Orders(), row.q3Orders(), row.q4Orders()},
                4, row.totalRevenue(), row.totalOrders())).toList();
        return ranking("Khách hàng", filter(data.label(), data.limit()), "Mã KH", false,
            "Số đơn đã giao", "Tổng tiền HĐ", data.singlePeriod(), data.monthMatrixMode(), data.monthCount(), rows);
    }

    private static Table products(StatisticsService.ProductSectionData data, String category) {
        var rows = data.singlePeriod() ? data.periodRows().stream().map(row -> single(
            row.productId(), row.productName(), categoryName(row.categoryName()), row.totalQuantity(), row.totalRevenue())).toList()
            : data.monthMatrixMode() ? data.monthMatrix().stream().map(row -> matrix(
                row.productId(), row.productName(), categoryName(row.categoryName()), row.monthRevenues(), row.monthQuantities(),
                data.monthCount(), row.totalRevenue(), row.totalQuantity())).toList()
            : data.matrix().stream().map(row -> matrix(row.productId(), row.productName(), categoryName(row.categoryName()),
                new BigDecimal[]{row.q1Revenue(), row.q2Revenue(), row.q3Revenue(), row.q4Revenue()},
                new long[]{row.q1Quantity(), row.q2Quantity(), row.q3Quantity(), row.q4Quantity()},
                4, row.totalRevenue(), row.totalQuantity())).toList();
        return ranking("Sản phẩm", filter(data.label(), data.limit()) + " · " + category, "Mã SP", true,
            "Số lượng bán", "Doanh thu", data.singlePeriod(), data.monthMatrixMode(), data.monthCount(), rows);
    }

    private static Table staff(StatisticsService.StaffSectionData data) {
        var rows = data.singlePeriod() ? data.periodRows().stream().map(row -> single(
            row.staffId(), row.staffName(), null, row.deliveredOrders(), row.totalSpent())).toList()
            : data.monthMatrixMode() ? data.monthMatrix().stream().map(row -> matrix(
                row.staffId(), row.staffName(), null, row.monthRevenues(), row.monthOrders(),
                data.monthCount(), row.totalRevenue(), row.totalOrders())).toList()
            : data.matrix().stream().map(row -> matrix(row.staffId(), row.staffName(), null,
                new BigDecimal[]{row.q1Revenue(), row.q2Revenue(), row.q3Revenue(), row.q4Revenue()},
                new long[]{row.q1Orders(), row.q2Orders(), row.q3Orders(), row.q4Orders()},
                4, row.totalRevenue(), row.totalOrders())).toList();
        return ranking("Nhân viên", filter(data.label(), data.limit()), "Mã NV", false,
            "Số đơn đã giao", "Tổng tiền HĐ", data.singlePeriod(), data.monthMatrixMode(), data.monthCount(), rows);
    }

    private static Table ranking(String title, String filter, String id, boolean hasCategory, String countLabel,
                                 String amountLabel, boolean single, boolean monthly, int months, List<List<Cell>> rows) {
        var columns = new ArrayList<>(List.of(id, title));
        if (hasCategory) columns.add("Danh mục");
        int labelColumns = columns.size();
        if (single) columns.add(countLabel);
        else IntStream.rangeClosed(1, monthly ? months : 4)
            .forEach(i -> columns.add((monthly ? "Tháng " : "Quý ") + i));
        columns.add(amountLabel);

        var total = new ArrayList<Cell>();
        if (!rows.isEmpty()) {
            total.add(Cell.text(""));
            total.add(Cell.text("Tổng cộng"));
            if (hasCategory) total.add(Cell.text(""));
            for (int i = labelColumns; i < columns.size(); i++) {
                final int index = i;
                var amount = rows.stream().map(row -> row.get(index).amount())
                    .filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
                long count = rows.stream().map(row -> row.get(index).number())
                    .filter(java.util.Objects::nonNull).mapToLong(Long::longValue).sum();
                total.add(!single ? Cell.amountAndCount(amount, count)
                    : i == labelColumns ? Cell.number(count) : Cell.amount(amount));
            }
        }
        columns.addFirst("STT");
        var numbered = IntStream.range(0, rows.size()).mapToObj(index -> {
            var row = new ArrayList<>(rows.get(index));
            row.addFirst(Cell.number(index + 1));
            return List.copyOf(row);
        }).toList();
        if (!total.isEmpty()) total.addFirst(Cell.text(""));
        return new Table(title, filter, columns, single ? "" : countLabel, numbered, total);
    }

    private static List<Cell> single(long id, String name, String category, long count, BigDecimal amount) {
        var cells = identity(id, name, category);
        cells.add(Cell.number(count));
        cells.add(Cell.amount(amount));
        return cells;
    }

    private static List<Cell> matrix(long id, String name, String category, BigDecimal[] amounts, long[] counts,
                                     int periods, BigDecimal amount, long count) {
        var cells = identity(id, name, category);
        for (int i = 0; i < periods; i++) cells.add(Cell.amountAndCount(amounts[i], counts[i]));
        cells.add(Cell.amountAndCount(amount, count));
        return cells;
    }

    private static List<Cell> identity(long id, String name, String category) {
        var cells = new ArrayList<>(List.of(Cell.number(id), Cell.text(name)));
        if (category != null) cells.add(Cell.text(category));
        return cells;
    }

    private static String categoryName(String name) {
        return name == null ? "—" : name;
    }

    private static String filter(String label, String limit) {
        return label + " · " + switch (limit) {
            case "TOP5" -> "Top 5";
            case "TOP10" -> "Top 10";
            default -> "Tất cả";
        };
    }

    private static String period(LocalDate from, LocalDate to) {
        return date(from) + " – " + date(to);
    }

    public static String date(LocalDate value) {
        return value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
