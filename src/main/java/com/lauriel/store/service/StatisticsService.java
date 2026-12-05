package com.lauriel.store.service;

import com.lauriel.store.dto.statistics.StatisticsReport;
import com.lauriel.store.entity.enums.OrderStatus;
import com.lauriel.store.entity.enums.SalesChannel;
import com.lauriel.store.exception.BadRequestException;
import com.lauriel.store.repository.StatisticsRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatisticsService {

    private final StatisticsRepository repository;
    private final Clock clock;

    public StatisticsService(
        StatisticsRepository repository,
        @Qualifier("pricingClock") Clock clock
    ) {
        this.repository = repository;
        this.clock = clock;
    }

    public record LastYearSummary(
        BigDecimal revenue,
        BigDecimal expense,
        LocalDate fromDate,
        LocalDate toDate
    ) {}

    @Transactional(readOnly = true)
    public LastYearSummary lastYearSummary() {
        LocalDate today = LocalDate.now(clock);
        LocalDate fromDate = today.minusYears(1);
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime until = today.plusDays(1).atStartOfDay();
        BigDecimal revenue = repository.orders(from, until).revenue();
        BigDecimal expense = repository.purchases(from, until).amount();
        return new LastYearSummary(revenue, expense, fromDate, today);
    }

    @Transactional(readOnly = true)
    public StatisticsReport report(
        String preset,
        LocalDate fromDate,
        LocalDate toDate,
        String groupBy,
        int threshold,
        int top
    ) {
        return report(
            "overview",
            preset,
            fromDate,
            toDate,
            groupBy,
            null,
            "QUARTER",
            "ALL",
            null,
            threshold,
            top
        );
    }

    @Transactional(readOnly = true)
    public StatisticsReport report(
        String tab,
        String preset,
        LocalDate fromDate,
        LocalDate toDate,
        String groupBy,
        Integer year,
        String periodType,
        String customerPeriod,
        Long categoryId,
        int threshold,
        int top
    ) {
        LocalDate today = LocalDate.now(clock);
        StatisticsReport.Range range = resolve(
            preset,
            fromDate,
            toDate,
            groupBy,
            threshold,
            top,
            today
        );
        LocalDateTime from = range.fromDate().atStartOfDay();
        LocalDateTime until = range.toDate().plusDays(1).atStartOfDay();
        var orders = repository.orders(from, until);
        BigDecimal aov =
            orders.delivered() == 0
                ? BigDecimal.ZERO
                : orders
                      .revenue()
                      .divide(
                          BigDecimal.valueOf(orders.delivered()),
                          2,
                          RoundingMode.HALF_UP
                      );
        BigDecimal cancelRate = percent(orders.cancelled(), orders.total());
        var sales = new StatisticsReport.Sales(
            orders.total(),
            orders.delivered(),
            orders.cancelled(),
            orders.revenue(),
            aov,
            cancelRate
        );

        var counts = repository.statuses(from, until);
        List<StatisticsReport.StatusPoint> statuses = new ArrayList<>();
        for (OrderStatus status : OrderStatus.values()) {
            long count = counts.getOrDefault(status, 0L);
            statuses.add(
                new StatisticsReport.StatusPoint(
                    status,
                    count,
                    percent(count, orders.total())
                )
            );
        }

        var inventory = repository.inventory(threshold);
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate yearStart = today.withDayOfYear(1);
        var todayOrders = repository.orders(
            today.atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );
        var monthOrders = repository.orders(
            monthStart.atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );
        var yearOrders = repository.orders(
            yearStart.atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );
        var allOrders = repository.orders(
            LocalDate.of(1970, 1, 1).atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );
        var monthPurchase = repository.purchases(
            monthStart.atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );
        var kpis = new StatisticsReport.Kpis(
            allOrders.revenue(),
            todayOrders.revenue(),
            monthOrders.revenue(),
            yearOrders.revenue(),
            todayOrders.total(),
            monthOrders.total(),
            allOrders.delivered(),
            allOrders.cancelled(),
            repository.customersCount(),
            repository.activeProducts(),
            inventory.activeVariants(),
            inventory.totalQuantity(),
            inventory.lowStock(),
            repository.draftReceipts(),
            monthPurchase.amount()
        );

        var promotion = repository.promotions(from, until);
        var totalDiscount = orders
            .voucherDiscount()
            .add(promotion.discount())
            .add(orders.orderPromotionDiscount());
        var discounts = new StatisticsReport.Discounts(
            orders.voucherDiscount(),
            promotion.discount(),
            orders.orderPromotionDiscount(),
            totalDiscount,
            orders.voucherOrders(),
            promotion.quantity(),
            orders.orderPromotionOrders()
        );
        LocalDateTime onlineSince = LocalDateTime.now(clock).minusMinutes(5);
        long newCustomersThisMonth = repository.customersCreated(
            monthStart.atStartOfDay(),
            today.plusDays(1).atStartOfDay()
        );

        int targetYear = (year != null && year >= 2000 && year <= 2100) ? year : today.getYear();
        String normPeriodType = (periodType != null && List.of("QUARTER", "MONTH", "YEAR", "CUSTOM", "DAY").contains(periodType.toUpperCase(Locale.ROOT)))
            ? periodType.toUpperCase(Locale.ROOT)
            : "QUARTER";
        if ("DAY".equals(normPeriodType)) {
            normPeriodType = "CUSTOM";
        }
        String normCustomerPeriod = (customerPeriod != null && !customerPeriod.isBlank())
            ? customerPeriod.toUpperCase(Locale.ROOT)
            : "ALL";

        LocalDateTime custFrom = from;
        LocalDateTime custUntil = until;
        if ("ALL".equals(normCustomerPeriod)) {
            custFrom = LocalDate.of(targetYear, 1, 1).atStartOfDay();
            custUntil = LocalDate.of(targetYear + 1, 1, 1).atStartOfDay();
        } else if ("Q1".equals(normCustomerPeriod)) {
            custFrom = LocalDate.of(targetYear, 1, 1).atStartOfDay();
            custUntil = LocalDate.of(targetYear, 4, 1).atStartOfDay();
        } else if ("Q2".equals(normCustomerPeriod)) {
            custFrom = LocalDate.of(targetYear, 4, 1).atStartOfDay();
            custUntil = LocalDate.of(targetYear, 7, 1).atStartOfDay();
        } else if ("Q3".equals(normCustomerPeriod)) {
            custFrom = LocalDate.of(targetYear, 7, 1).atStartOfDay();
            custUntil = LocalDate.of(targetYear, 10, 1).atStartOfDay();
        } else if ("Q4".equals(normCustomerPeriod)) {
            custFrom = LocalDate.of(targetYear, 10, 1).atStartOfDay();
            custUntil = LocalDate.of(targetYear + 1, 1, 1).atStartOfDay();
        } else if (normCustomerPeriod.matches("^M([1-9]|1[0-2])$")) {
            int m = Integer.parseInt(normCustomerPeriod.substring(1));
            custFrom = LocalDate.of(targetYear, m, 1).atStartOfDay();
            custUntil = custFrom.plusMonths(1);
        }

        var customerSpending = repository.customerSpendings(custFrom, custUntil, 200);

        List<StatisticsReport.PeriodFinancialSummary> periodFinancials;
        if ("MONTH".equals(normPeriodType)) {
            List<StatisticsReport.PeriodFinancialSummary> allMonths = repository.financialByMonth(targetYear);
            if (fromDate != null && toDate != null
                && fromDate.getYear() == targetYear && toDate.getYear() == targetYear
                && fromDate.getMonthValue() == toDate.getMonthValue()
                && fromDate.getDayOfMonth() == 1
                && toDate.getDayOfMonth() == toDate.lengthOfMonth()) {
                String targetKey = String.format("T%02d", fromDate.getMonthValue());
                periodFinancials = singlePeriodList(allMonths, targetKey);
            } else {
                int span = matchMonthSpan(fromDate, toDate, targetYear);
                periodFinancials = span < 12 ? monthSpanList(allMonths, span, targetYear) : allMonths;
            }
        } else if ("YEAR".equals(normPeriodType)) {
            List<StatisticsReport.PeriodFinancialSummary> allYears = repository.financialByYear();
            String targetKey = String.valueOf(targetYear);
            List<StatisticsReport.PeriodFinancialSummary> filtered = singlePeriodList(allYears, targetKey);
            if (filtered.isEmpty()) {
                var emptyRow = new StatisticsReport.PeriodFinancialSummary(
                    targetKey,
                    "Năm " + targetYear,
                    0,
                    BigDecimal.ZERO,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
                );
                var totalRow = new StatisticsReport.PeriodFinancialSummary(
                    "TOTAL",
                    "Tổng cộng",
                    0,
                    BigDecimal.ZERO,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
                );
                periodFinancials = List.of(emptyRow, totalRow);
            } else {
                periodFinancials = filtered;
            }
        } else {
            List<StatisticsReport.PeriodFinancialSummary> allQuarters = repository.financialByQuarter(targetYear);
            Integer matchedQuarter = matchQuarterRange(fromDate, toDate, targetYear);
            if (matchedQuarter != null) {
                periodFinancials = singlePeriodList(allQuarters, "Q" + matchedQuarter);
            } else {
                periodFinancials = allQuarters;
            }
        }

        var productMatrix = repository.productQuarterMatrix(targetYear, categoryId);
        var productTotals = repository.calculateProductQuarterTotals(productMatrix);
        var customerMatrix = repository.customerQuarterMatrix(targetYear);
        var customerTotals = repository.calculateCustomerQuarterTotals(customerMatrix);
        var dailyInvoices = repository.dailyInvoices(from, until);
        var invoiceList = repository.invoiceList(from, until, 200);

        List<Integer> availableYears = repository.availableYears();
        if (!availableYears.contains(targetYear)) {
            availableYears = new ArrayList<>(availableYears);
            availableYears.add(targetYear);
            availableYears.sort(Collections.reverseOrder());
        }

        return new StatisticsReport(
            range,
            kpis,
            sales,
            revenueSeries(range, repository.revenueDaily(from, until)),
            statuses,
            repository.topProducts(from, until, top, false),
            repository.topProducts(from, until, top, true),
            repository.topVariants(from, until, top),
            repository.topCustomers(from, until, top, false),
            repository.topCustomers(from, until, top, true),
            inventory,
            repository.stockVariants(threshold, top, true),
            repository.stockVariants(threshold, top, false),
            repository.purchases(from, until),
            purchaseSeries(range, repository.purchasesDaily(from, until)),
            repository.topSuppliers(from, until, top),
            discounts,
            repository.topVouchers(from, until, top, false),
            repository.topVouchers(from, until, top, true),
            repository.topPromotionProducts(from, until, top),
            repository.topOrderPromotions(from, until, top, false),
            repository.topOrderPromotions(from, until, top, true),
            repository.soldQuantity(from, until),
            repository.customersWithOrders(from, until),
            newCustomersThisMonth,
            customerSeries(range, repository.customersDaily(from, until)),
            channelPerformance(repository.channelPerformance(from, until)),
            repository.engagement(onlineSince),
            repository.onlineCustomers(onlineSince, top),
            repository.cartInterest(top),
            customerSpending,
            dailyInvoices,
            invoiceList,
            periodFinancials,
            productMatrix,
            productTotals,
            customerMatrix,
            customerTotals,
            targetYear,
            normPeriodType,
            normCustomerPeriod,
            availableYears,
            repository.staffActivities(from, until)
        );
    }

    private static List<StatisticsReport.ChannelPerformance> channelPerformance(
        List<StatisticsRepository.ChannelAggregate> aggregates
    ) {
        Map<SalesChannel, StatisticsRepository.ChannelAggregate> byChannel =
            new LinkedHashMap<>();
        aggregates.forEach(row -> {
            SalesChannel channel =
                row.channel() == SalesChannel.UNKNOWN
                    ? SalesChannel.MOBILE
                    : row.channel();
            byChannel.merge(
                channel,
                new StatisticsRepository.ChannelAggregate(
                    channel,
                    row.buyers(),
                    row.orders(),
                    row.delivered(),
                    row.cancelled(),
                    row.revenue()
                ),
                (a, b) ->
                    new StatisticsRepository.ChannelAggregate(
                        channel,
                        a.buyers() + b.buyers(),
                        a.orders() + b.orders(),
                        a.delivered() + b.delivered(),
                        a.cancelled() + b.cancelled(),
                        a.revenue().add(b.revenue())
                    )
            );
        });
        long buyers = byChannel
            .values()
            .stream()
            .mapToLong(StatisticsRepository.ChannelAggregate::buyers)
            .sum();
        long orders = byChannel
            .values()
            .stream()
            .mapToLong(StatisticsRepository.ChannelAggregate::orders)
            .sum();
        List<StatisticsReport.ChannelPerformance> result = new ArrayList<>();
        for (SalesChannel channel : List.of(
            SalesChannel.WEB,
            SalesChannel.MOBILE
        )) {
            var row = byChannel.getOrDefault(
                channel,
                new StatisticsRepository.ChannelAggregate(
                    channel,
                    0,
                    0,
                    0,
                    0,
                    BigDecimal.ZERO
                )
            );
            BigDecimal average =
                row.delivered() == 0
                    ? BigDecimal.ZERO
                    : row
                          .revenue()
                          .divide(
                              BigDecimal.valueOf(row.delivered()),
                              2,
                              RoundingMode.HALF_UP
                          );
            result.add(
                new StatisticsReport.ChannelPerformance(
                    channel,
                    row.buyers(),
                    row.orders(),
                    row.delivered(),
                    row.cancelled(),
                    row.revenue(),
                    average,
                    percent(row.buyers(), buyers),
                    percent(row.orders(), orders)
                )
            );
        }
        return result;
    }

    public StatisticsReport.Range resolve(
        String preset,
        LocalDate from,
        LocalDate to,
        String groupBy,
        int threshold,
        int top,
        LocalDate today
    ) {
        if (threshold < 0 || threshold > 100000) {
            throw new BadRequestException(
                "Ngưỡng tồn hàng phải từ 0 đến 100.000."
            );
        }
        if (top != 5 && top != 10) {
            throw new BadRequestException("Chỉ hỗ trợ Top 5 hoặc Top 10.");
        }
        String selected =
            preset == null || preset.isBlank()
                ? "LAST_30"
                : preset.toUpperCase(Locale.ROOT);
        if (from != null || to != null) {
            if (from == null || to == null) throw new BadRequestException(
                "Cần nhập đủ ngày bắt đầu và ngày kết thúc."
            );
            selected = "CUSTOM";
        } else {
            switch (selected) {
                case "TODAY" -> {
                    from = today;
                    to = today;
                }
                case "LAST_7" -> {
                    from = today.minusDays(6);
                    to = today;
                }
                case "LAST_30" -> {
                    from = today.minusDays(29);
                    to = today;
                }
                case "THIS_MONTH" -> {
                    from = today.withDayOfMonth(1);
                    to = today;
                }
                case "THIS_QUARTER" -> {
                    int firstMonth = ((today.getMonthValue() - 1) / 3) * 3 + 1;
                    from = LocalDate.of(today.getYear(), firstMonth, 1);
                    to = today;
                }
                case "THIS_YEAR" -> {
                    from = today.withDayOfYear(1);
                    to = today;
                }
                default -> throw new BadRequestException(
                    "Bộ lọc thời gian không hợp lệ."
                );
            }
        }
        if (from.isAfter(to)) throw new BadRequestException(
            "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc."
        );
        if (ChronoUnit.DAYS.between(from, to) > 366) {
            throw new BadRequestException("Khoảng thống kê tối đa 366 ngày.");
        }
        String unit =
            groupBy == null || groupBy.isBlank()
                ? ChronoUnit.DAYS.between(from, to) > 90
                    ? "MONTH"
                    : "DAY"
                : groupBy.toUpperCase(Locale.ROOT);
        if (!List.of("DAY", "MONTH", "QUARTER", "YEAR").contains(unit)) {
            throw new BadRequestException("Kiểu nhóm thời gian không hợp lệ.");
        }
        return new StatisticsReport.Range(
            selected,
            from,
            to,
            unit,
            threshold,
            top
        );
    }

    private static BigDecimal percent(long part, long whole) {
        if (whole == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(part)
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(whole), 2, RoundingMode.HALF_UP);
    }

    private static String label(LocalDate day, String unit) {
        return switch (unit) {
            case "MONTH" -> String.format(
                Locale.ROOT,
                "%04d-%02d",
                day.getYear(),
                day.getMonthValue()
            );
            case "QUARTER" -> day.getYear() +
                "-Q" +
                ((day.getMonthValue() - 1) / 3 + 1);
            case "YEAR" -> String.valueOf(day.getYear());
            default -> day.toString();
        };
    }

    private static List<StatisticsReport.RevenuePoint> revenueSeries(
        StatisticsReport.Range range,
        List<StatisticsRepository.DailyRevenue> daily
    ) {
        Map<String, BigDecimal> revenue = new LinkedHashMap<>();
        Map<String, Long> counts = new LinkedHashMap<>();
        for (
            LocalDate day = range.fromDate();
            !day.isAfter(range.toDate());
            day = day.plusDays(1)
        ) {
            String key = label(day, range.groupBy());
            revenue.putIfAbsent(key, BigDecimal.ZERO);
            counts.putIfAbsent(key, 0L);
        }
        for (var row : daily) {
            String key = label(row.date(), range.groupBy());
            revenue.merge(key, row.revenue(), BigDecimal::add);
            counts.merge(key, row.orders(), Long::sum);
        }
        List<StatisticsReport.RevenuePoint> points = new ArrayList<>();
        revenue.forEach((key, value) ->
            points.add(
                new StatisticsReport.RevenuePoint(key, value, counts.get(key))
            )
        );
        return points;
    }

    private static List<StatisticsReport.PurchasePoint> purchaseSeries(
        StatisticsReport.Range range,
        List<StatisticsRepository.DailyPurchase> daily
    ) {
        Map<String, StatisticsReport.PurchasePoint> points =
            new LinkedHashMap<>();
        for (
            LocalDate day = range.fromDate();
            !day.isAfter(range.toDate());
            day = day.plusDays(1)
        ) {
            String key = label(day, range.groupBy());
            points.putIfAbsent(
                key,
                new StatisticsReport.PurchasePoint(key, 0, BigDecimal.ZERO, 0)
            );
        }
        for (var row : daily) {
            String key = label(row.date(), range.groupBy());
            var old = points.get(key);
            points.put(
                key,
                new StatisticsReport.PurchasePoint(
                    key,
                    old.receipts() + row.receipts(),
                    old.amount().add(row.amount()),
                    old.quantity() + row.quantity()
                )
            );
        }
        return new ArrayList<>(points.values());
    }

    private static List<StatisticsReport.CustomerPoint> customerSeries(
        StatisticsReport.Range range,
        List<StatisticsRepository.DailyCustomers> daily
    ) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (
            LocalDate day = range.fromDate();
            !day.isAfter(range.toDate());
            day = day.plusDays(1)
        ) {
            counts.putIfAbsent(label(day, range.groupBy()), 0L);
        }
        for (var row : daily)
            counts.merge(
                label(row.date(), range.groupBy()),
                row.count(),
                Long::sum
            );
        List<StatisticsReport.CustomerPoint> points = new ArrayList<>();
        counts.forEach((key, value) ->
            points.add(new StatisticsReport.CustomerPoint(key, value))
        );
        return points;
    }

    public record CustomerSectionData(
        String mode,
        int year,
        LocalDate fromDate,
        LocalDate toDate,
        boolean singlePeriod,
        boolean monthMatrixMode,
        int monthCount,
        String label,
        String limit,
        List<StatisticsReport.CustomerQuarterMatrix> matrix,
        StatisticsReport.CustomerQuarterTotals matrixTotals,
        List<StatisticsRepository.CustomerMonthMatrix> monthMatrix,
        StatisticsRepository.CustomerMonthTotals monthTotals,
        List<StatisticsReport.CustomerSpendingSummary> periodRows,
        long totalDeliveredOrders,
        BigDecimal totalSpent
    ) {}

    public record StaffSectionData(
        String mode,
        int year,
        LocalDate fromDate,
        LocalDate toDate,
        boolean singlePeriod,
        boolean monthMatrixMode,
        int monthCount,
        String label,
        String limit,
        List<StatisticsRepository.StaffQuarterMatrix> matrix,
        StatisticsRepository.StaffQuarterTotals matrixTotals,
        List<StatisticsRepository.StaffMonthMatrix> monthMatrix,
        StatisticsRepository.StaffMonthTotals monthTotals,
        List<StatisticsRepository.StaffPeriodSummary> periodRows,
        long totalDeliveredOrders,
        BigDecimal totalSpent
    ) {}

    public record ProductSectionData(
        String mode,
        int year,
        LocalDate fromDate,
        LocalDate toDate,
        boolean singlePeriod,
        boolean monthMatrixMode,
        int monthCount,
        String label,
        String limit,
        List<StatisticsReport.ProductQuarterMatrix> matrix,
        StatisticsReport.ProductQuarterTotals matrixTotals,
        List<StatisticsRepository.ProductMonthMatrix> monthMatrix,
        StatisticsRepository.ProductMonthTotals monthTotals,
        List<StatisticsReport.ProductQuarterMatrix> periodRows,
        long totalQuantity,
        BigDecimal totalRevenue
    ) {}

    private record SectionPeriod(
        String mode,
        int year,
        LocalDate fromDate,
        LocalDate toDate,
        boolean singlePeriod,
        boolean monthMatrixMode,
        int monthCount,
        String label
    ) {}

    private static String normalizeSectionLimit(String limit) {
        if (limit == null) return "TOP10";
        String upper = limit.trim().toUpperCase(Locale.ROOT);
        return switch (upper) {
            case "TOP5", "5" -> "TOP5";
            case "ALL" -> "ALL";
            default -> "TOP10";
        };
    }

    private static <T> List<T> limitRows(List<T> rows, String normLimit) {
        if ("TOP5".equals(normLimit)) return rows.stream().limit(5).toList();
        if ("TOP10".equals(normLimit)) return rows.stream().limit(10).toList();
        return rows;
    }

    @Transactional(readOnly = true)
    public CustomerSectionData customerSection(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate
    ) {
        return customerSection(mode, year, fromDate, toDate, "TOP10");
    }

    private static int matchMonthSpan(LocalDate fromDate, LocalDate toDate, int year) {
        if (fromDate == null || toDate == null) return 12;
        if (fromDate.getYear() != year || toDate.getYear() != year) return 12;
        if (fromDate.getMonthValue() != 1 || fromDate.getDayOfMonth() != 1) return 12;
        int endMonth = toDate.getMonthValue();
        if ((endMonth == 3 || endMonth == 6 || endMonth == 9)
            && toDate.getDayOfMonth() == toDate.lengthOfMonth()) {
            return endMonth;
        }
        return 12;
    }

    private static List<StatisticsReport.PeriodFinancialSummary> monthSpanList(
        List<StatisticsReport.PeriodFinancialSummary> allMonths,
        int span,
        int year
    ) {
        List<StatisticsReport.PeriodFinancialSummary> result = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalReceipts = 0;
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (int m = 1; m <= span; m++) {
            String key = String.format("T%02d", m);
            for (var item : allMonths) {
                if (key.equals(item.periodKey())) {
                    result.add(item);
                    totalOrders += item.orderCount();
                    totalRevenue = totalRevenue.add(item.revenue());
                    totalReceipts += item.receiptCount();
                    totalExpense = totalExpense.add(item.expense());
                    break;
                }
            }
        }
        BigDecimal totalProfit = totalRevenue.subtract(totalExpense);
        BigDecimal totalMargin = totalRevenue.compareTo(BigDecimal.ZERO) > 0
            ? totalProfit.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        result.add(new StatisticsReport.PeriodFinancialSummary(
            "TOTAL",
            "Tổng " + span + " tháng đầu năm " + year,
            totalOrders, totalRevenue, totalReceipts, totalExpense, totalProfit, totalMargin
        ));
        return result;
    }

    private static List<StatisticsRepository.CustomerMonthMatrix> sliceCustomerMonths(
        List<StatisticsRepository.CustomerMonthMatrix> rows,
        int monthCount
    ) {
        if (monthCount >= 12) return rows;
        return rows.stream()
            .map(r -> {
                BigDecimal rev = BigDecimal.ZERO;
                long ord = 0;
                for (int i = 0; i < monthCount; i++) {
                    rev = rev.add(r.monthRevenues()[i]);
                    ord += r.monthOrders()[i];
                }
                return new StatisticsRepository.CustomerMonthMatrix(
                    r.customerId(), r.customerName(), r.phone(), r.email(),
                    r.monthRevenues(), r.monthOrders(), rev, ord
                );
            })
            .filter(r -> r.totalOrders() > 0 || r.totalRevenue().compareTo(BigDecimal.ZERO) > 0)
            .sorted((a, b) -> {
                int cmp = b.totalRevenue().compareTo(a.totalRevenue());
                return cmp != 0 ? cmp : Long.compare(a.customerId(), b.customerId());
            })
            .toList();
    }

    private static List<StatisticsRepository.StaffMonthMatrix> sliceStaffMonths(
        List<StatisticsRepository.StaffMonthMatrix> rows,
        int monthCount
    ) {
        if (monthCount >= 12) return rows;
        return rows.stream()
            .map(r -> {
                BigDecimal rev = BigDecimal.ZERO;
                long ord = 0;
                for (int i = 0; i < monthCount; i++) {
                    rev = rev.add(r.monthRevenues()[i]);
                    ord += r.monthOrders()[i];
                }
                return new StatisticsRepository.StaffMonthMatrix(
                    r.staffId(), r.staffName(), r.username(), r.roleName(),
                    r.monthRevenues(), r.monthOrders(), rev, ord
                );
            })
            .filter(r -> r.totalOrders() > 0 || r.totalRevenue().compareTo(BigDecimal.ZERO) > 0)
            .sorted((a, b) -> {
                int cmp = b.totalRevenue().compareTo(a.totalRevenue());
                return cmp != 0 ? cmp : Long.compare(a.staffId(), b.staffId());
            })
            .toList();
    }

    private static List<StatisticsRepository.ProductMonthMatrix> sliceProductMonths(
        List<StatisticsRepository.ProductMonthMatrix> rows,
        int monthCount
    ) {
        if (monthCount >= 12) return rows;
        return rows.stream()
            .map(r -> {
                BigDecimal rev = BigDecimal.ZERO;
                long qty = 0;
                for (int i = 0; i < monthCount; i++) {
                    rev = rev.add(r.monthRevenues()[i]);
                    qty += r.monthQuantities()[i];
                }
                return new StatisticsRepository.ProductMonthMatrix(
                    r.productId(), r.productName(), r.categoryName(),
                    r.monthRevenues(), r.monthQuantities(), rev, qty
                );
            })
            .filter(r -> r.totalQuantity() > 0 || r.totalRevenue().compareTo(BigDecimal.ZERO) > 0)
            .sorted((a, b) -> {
                int cmp = b.totalRevenue().compareTo(a.totalRevenue());
                return cmp != 0 ? cmp : Long.compare(a.productId(), b.productId());
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public CustomerSectionData customerSection(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate,
        String limit
    ) {
        String normLimit = normalizeSectionLimit(limit);
        SectionPeriod p = resolveSectionPeriod(mode, year, fromDate, toDate);
        if (!p.singlePeriod()) {
            if (p.monthMatrixMode()) {
                var sliced = sliceCustomerMonths(repository.customerMonthMatrix(p.year()), p.monthCount());
                var mMatrix = limitRows(sliced, normLimit);
                var mTotals = repository.calculateCustomerMonthTotals(mMatrix);
                return new CustomerSectionData(
                    p.mode(), p.year(), p.fromDate(), p.toDate(), false, true, p.monthCount(), p.label(), normLimit,
                    List.of(), null, mMatrix, mTotals, List.of(), 0L, BigDecimal.ZERO
                );
            }
            var matrix = limitRows(repository.customerQuarterMatrix(p.year()), normLimit);
            var totals = repository.calculateCustomerQuarterTotals(matrix);
            return new CustomerSectionData(
                p.mode(), p.year(), p.fromDate(), p.toDate(), false, false, 12, p.label(), normLimit,
                matrix, totals, List.of(), null, List.of(), 0L, BigDecimal.ZERO
            );
        }
        int fetchLimit = "ALL".equals(normLimit) ? 1000 : ("TOP5".equals(normLimit) ? 50 : 100);
        var rows = limitRows(
            repository.customerSpendings(
                p.fromDate().atStartOfDay(),
                p.toDate().plusDays(1).atStartOfDay(),
                fetchLimit
            ).stream().filter(r -> r.deliveredOrders() > 0).toList(),
            normLimit
        );
        long totalOrders = rows.stream().mapToLong(StatisticsReport.CustomerSpendingSummary::deliveredOrders).sum();
        BigDecimal totalSpent = rows.stream()
            .map(StatisticsReport.CustomerSpendingSummary::totalSpent)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CustomerSectionData(
            p.mode(), p.year(), p.fromDate(), p.toDate(), true, false, 12, p.label(), normLimit,
            List.of(), null, List.of(), null, rows, totalOrders, totalSpent
        );
    }

    @Transactional(readOnly = true)
    public StaffSectionData staffSection(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate,
        String limit
    ) {
        String normLimit = normalizeSectionLimit(limit);
        SectionPeriod p = resolveSectionPeriod(mode, year, fromDate, toDate);
        if (!p.singlePeriod()) {
            if (p.monthMatrixMode()) {
                var sliced = sliceStaffMonths(repository.staffMonthMatrix(p.year()), p.monthCount());
                var mMatrix = limitRows(sliced, normLimit);
                var mTotals = repository.calculateStaffMonthTotals(mMatrix);
                return new StaffSectionData(
                    p.mode(), p.year(), p.fromDate(), p.toDate(), false, true, p.monthCount(), p.label(), normLimit,
                    List.of(), null, mMatrix, mTotals, List.of(), 0L, BigDecimal.ZERO
                );
            }
            var matrix = limitRows(repository.staffQuarterMatrix(p.year()), normLimit);
            var totals = repository.calculateStaffQuarterTotals(matrix);
            return new StaffSectionData(
                p.mode(), p.year(), p.fromDate(), p.toDate(), false, false, 12, p.label(), normLimit,
                matrix, totals, List.of(), null, List.of(), 0L, BigDecimal.ZERO
            );
        }
        int fetchLimit = "ALL".equals(normLimit) ? 1000 : ("TOP5".equals(normLimit) ? 50 : 100);
        var rows = limitRows(
            repository.staffPeriodSummaries(
                p.fromDate().atStartOfDay(),
                p.toDate().plusDays(1).atStartOfDay(),
                fetchLimit
            ),
            normLimit
        );
        long totalOrders = rows.stream().mapToLong(StatisticsRepository.StaffPeriodSummary::deliveredOrders).sum();
        BigDecimal totalSpent = rows.stream()
            .map(StatisticsRepository.StaffPeriodSummary::totalSpent)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new StaffSectionData(
            p.mode(), p.year(), p.fromDate(), p.toDate(), true, false, 12, p.label(), normLimit,
            List.of(), null, List.of(), null, rows, totalOrders, totalSpent
        );
    }

    @Transactional(readOnly = true)
    public ProductSectionData productSection(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate,
        Long categoryId
    ) {
        return productSection(mode, year, fromDate, toDate, categoryId, "TOP10");
    }

    @Transactional(readOnly = true)
    public ProductSectionData productSection(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate,
        Long categoryId,
        String limit
    ) {
        String normLimit = normalizeSectionLimit(limit);
        SectionPeriod p = resolveSectionPeriod(mode, year, fromDate, toDate);
        if (!p.singlePeriod()) {
            if (p.monthMatrixMode()) {
                var sliced = sliceProductMonths(repository.productMonthMatrix(p.year(), categoryId), p.monthCount());
                var mMatrix = limitRows(sliced, normLimit);
                var mTotals = repository.calculateProductMonthTotals(mMatrix);
                return new ProductSectionData(
                    p.mode(), p.year(), p.fromDate(), p.toDate(), false, true, p.monthCount(), p.label(), normLimit,
                    List.of(), null, mMatrix, mTotals, List.of(), 0L, BigDecimal.ZERO
                );
            }
            var matrix = limitRows(repository.productQuarterMatrix(p.year(), categoryId), normLimit);
            var totals = repository.calculateProductQuarterTotals(matrix);
            return new ProductSectionData(
                p.mode(), p.year(), p.fromDate(), p.toDate(), false, false, 12, p.label(), normLimit,
                matrix, totals, List.of(), null, List.of(), 0L, BigDecimal.ZERO
            );
        }
        var rows = limitRows(
            repository.productPeriodSummary(
                p.fromDate().atStartOfDay(),
                p.toDate().plusDays(1).atStartOfDay(),
                categoryId
            ),
            normLimit
        );
        long totalQty = rows.stream().mapToLong(StatisticsReport.ProductQuarterMatrix::totalQuantity).sum();
        BigDecimal totalRev = rows.stream()
            .map(StatisticsReport.ProductQuarterMatrix::totalRevenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ProductSectionData(
            p.mode(), p.year(), p.fromDate(), p.toDate(), true, false, 12, p.label(), normLimit,
            List.of(), null, List.of(), null, rows, totalQty, totalRev
        );
    }

    private SectionPeriod resolveSectionPeriod(
        String mode,
        Integer year,
        LocalDate fromDate,
        LocalDate toDate
    ) {
        LocalDate today = LocalDate.now(clock);
        int targetYear = (year != null && year >= 2000 && year <= 2100) ? year : today.getYear();
        String normMode = (mode != null && List.of("CUSTOM", "MONTH", "QUARTER", "YEAR", "DAY").contains(mode.toUpperCase(Locale.ROOT)))
            ? mode.toUpperCase(Locale.ROOT)
            : "QUARTER";
        if ("DAY".equals(normMode)) {
            normMode = "CUSTOM";
        }
        var fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return switch (normMode) {
            case "CUSTOM" -> {
                LocalDate f = fromDate != null ? fromDate : today.minusDays(29);
                LocalDate t = toDate != null ? toDate : today;
                if (f.isAfter(t)) {
                    LocalDate tmp = f;
                    f = t;
                    t = tmp;
                }
                yield new SectionPeriod("CUSTOM", targetYear, f, t, true, false, 12, "Từ " + fmt.format(f) + " đến " + fmt.format(t));
            }
            case "MONTH" -> {
                if (fromDate != null && toDate != null
                    && fromDate.getYear() == targetYear && toDate.getYear() == targetYear
                    && fromDate.getMonthValue() == toDate.getMonthValue()
                    && fromDate.getDayOfMonth() == 1
                    && toDate.getDayOfMonth() == toDate.lengthOfMonth()) {
                    yield new SectionPeriod(
                        "MONTH", targetYear, fromDate, toDate, true, false, 1,
                        String.format("Tháng %02d/%d", fromDate.getMonthValue(), targetYear)
                    );
                }
                int span = matchMonthSpan(fromDate, toDate, targetYear);
                LocalDate f = LocalDate.of(targetYear, 1, 1);
                LocalDate t = LocalDate.of(targetYear, span, 1);
                t = t.withDayOfMonth(t.lengthOfMonth());
                String lbl = span == 12
                    ? "12 Tháng (Năm " + targetYear + ")"
                    : span + " Tháng (T1 - T" + span + ", Năm " + targetYear + ")";
                yield new SectionPeriod("MONTH", targetYear, f, t, false, true, span, lbl);
            }
            case "YEAR" -> {
                LocalDate f = LocalDate.of(targetYear, 1, 1);
                LocalDate t = LocalDate.of(targetYear, 12, 31);
                yield new SectionPeriod("YEAR", targetYear, f, t, true, false, 12, "Năm " + targetYear);
            }
            default -> {
                Integer q = matchQuarterRange(fromDate, toDate, targetYear);
                if (q != null) {
                    yield new SectionPeriod("QUARTER", targetYear, fromDate, toDate, true, false, 12, "Quý " + q + " (Năm " + targetYear + ")");
                }
                LocalDate f = LocalDate.of(targetYear, 1, 1);
                LocalDate t = LocalDate.of(targetYear, 12, 31);
                yield new SectionPeriod("QUARTER", targetYear, f, t, false, false, 12, "4 Quý (Năm " + targetYear + ")");
            }
        };
    }

    private static List<StatisticsReport.PeriodFinancialSummary> singlePeriodList(
        List<StatisticsReport.PeriodFinancialSummary> all,
        String targetKey
    ) {
        for (var row : all) {
            if (targetKey.equals(row.periodKey())) {
                var totalRow = new StatisticsReport.PeriodFinancialSummary(
                    "TOTAL",
                    "Tổng cộng",
                    row.orderCount(),
                    row.revenue(),
                    row.receiptCount(),
                    row.expense(),
                    row.profit(),
                    row.profitMargin()
                );
                return List.of(row, totalRow);
            }
        }
        return List.of();
    }

    private static Integer matchQuarterRange(LocalDate fromDate, LocalDate toDate, int targetYear) {
        if (fromDate == null || toDate == null
            || fromDate.getYear() != targetYear || toDate.getYear() != targetYear
            || fromDate.getDayOfMonth() != 1
            || toDate.getDayOfMonth() != toDate.lengthOfMonth()) {
            return null;
        }
        int mStart = fromDate.getMonthValue();
        int mEnd = toDate.getMonthValue();
        if (mStart == 1 && mEnd == 3) return 1;
        if (mStart == 4 && mEnd == 6) return 2;
        if (mStart == 7 && mEnd == 9) return 3;
        if (mStart == 10 && mEnd == 12) return 4;
        return null;
    }
}
