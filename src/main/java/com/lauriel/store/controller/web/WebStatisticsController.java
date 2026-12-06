package com.lauriel.store.controller.web;

import com.lauriel.store.dto.statistics.StatisticsReport;
import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.repository.CategoryRepository;
import com.lauriel.store.service.DashboardStatisticsExport;
import com.lauriel.store.service.StatisticsExcelExportService;
import com.lauriel.store.service.StatisticsService;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
public class WebStatisticsController {

    private final StatisticsService statistics;
    private final StatisticsExcelExportService exportService;
    private final com.lauriel.store.service.StatisticsPdfExportService pdfExportService;
    private final WebViewSupport viewSupport;
    private final CategoryRepository categoryRepository;

    public WebStatisticsController(
        StatisticsService statistics,
        StatisticsExcelExportService exportService,
        com.lauriel.store.service.StatisticsPdfExportService pdfExportService,
        WebViewSupport viewSupport,
        CategoryRepository categoryRepository
    ) {
        this.statistics = statistics;
        this.exportService = exportService;
        this.pdfExportService = pdfExportService;
        this.viewSupport = viewSupport;
        this.categoryRepository = categoryRepository;
    }

    private String resolveTab(String tab, String section) {
        if (tab != null && !tab.isBlank()) {
            return switch (tab) {
                case "sales" -> "profit-loss";
                case "products" -> "products-quarter";
                default -> tab;
            };
        }
        if (section != null && !section.isBlank()) {
            return switch (section) {
                case "sales" -> "profit-loss";
                case "products" -> "products-quarter";
                case "customers" -> "customers";
                case "date-range" -> "date-range";
                case "profit-loss" -> "profit-loss";
                case "products-quarter" -> "products-quarter";
                default -> "overview";
            };
        }
        return "date-range";
    }

    @GetMapping("/manage/statistics/print")
    public String printReport(
        @RequestParam(required = false) String tab,
        @RequestParam(defaultValue = "date-range") String section,
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "QUARTER") String periodType,
        @RequestParam(defaultValue = "ALL") String customerPeriod,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        String activeTab = resolveTab(tab, section);
        addReport(
            model,
            activeTab,
            preset,
            fromDate,
            toDate,
            groupBy,
            year,
            periodType,
            customerPeriod,
            categoryId,
            threshold,
            top
        );
        model.addAttribute("preset", preset);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("groupBy", groupBy);
        model.addAttribute("threshold", threshold);
        model.addAttribute("top", top);
        return "manage/statistics-print";
    }

    @GetMapping("/manage/statistics/export.pdf")
    public void exportPdf(
        @RequestParam(required = false) String tab,
        @RequestParam(defaultValue = "date-range") String section,
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "QUARTER") String periodType,
        @RequestParam(defaultValue = "ALL") String customerPeriod,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        HttpServletResponse response
    ) throws IOException {
        String activeTab = resolveTab(tab, section);
        StatisticsReport report = statistics.report(
            activeTab,
            preset,
            fromDate,
            toDate,
            groupBy,
            year,
            periodType,
            customerPeriod,
            categoryId,
            threshold,
            top
        );

        String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        String filename = "statistics_report_" + activeTab + "_" + timestamp + ".pdf";

        response.setContentType("application/pdf");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        pdfExportService.exportReportPdf(
            report,
            activeTab,
            preset,
            fromDate,
            toDate,
            groupBy,
            threshold,
            top,
            response.getOutputStream()
        );
        response.flushBuffer();
    }

    @GetMapping("/manage/statistics/export.xlsx")
    public void exportExcel(
        @RequestParam(required = false) String tab,
        @RequestParam(required = false) String section,
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "QUARTER") String periodType,
        @RequestParam(defaultValue = "ALL") String customerPeriod,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        HttpServletResponse response
    ) throws IOException {
        String activeTab = resolveTab(tab, section);
        StatisticsReport report = statistics.report(
            activeTab,
            preset,
            fromDate,
            toDate,
            groupBy,
            year,
            periodType,
            customerPeriod,
            categoryId,
            threshold,
            top
        );

        String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        String filename = "statistics_report_" + activeTab + "_" + timestamp + ".xlsx";

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        exportService.exportReport(report, activeTab, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping("/manage/statistics")
    public String dashboard(
        @RequestParam(required = false) String tab,
        @RequestParam(required = false) String section,
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "QUARTER") String periodType,
        @RequestParam(defaultValue = "ALL") String customerPeriod,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(defaultValue = "QUARTER") String custMode,
        @RequestParam(required = false) Integer custYear,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate custFromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate custToDate,
        @RequestParam(defaultValue = "TOP10") String custLimit,
        @RequestParam(defaultValue = "QUARTER") String prodMode,
        @RequestParam(required = false) Integer prodYear,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prodFromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prodToDate,
        @RequestParam(defaultValue = "TOP10") String prodLimit,
        @RequestParam(defaultValue = "QUARTER") String staffMode,
        @RequestParam(required = false) Integer staffYear,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate staffFromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate staffToDate,
        @RequestParam(defaultValue = "TOP10") String staffLimit,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        @RequestParam(defaultValue = "false") boolean sharedPeriod,
        @RequestParam(defaultValue = "web") String format,
        HttpServletRequest request,
        HttpServletResponse response,
        Model model
    ) throws IOException {
        String activeTab = (tab != null && !tab.isBlank()) ? tab : "all";
        addReport(
            model,
            activeTab,
            preset,
            fromDate,
            toDate,
            groupBy,
            year,
            periodType,
            customerPeriod,
            categoryId,
            threshold,
            top
        );
        var report = (StatisticsReport) model.getAttribute("report");
        var lastYear = sharedPeriod ? null : statistics.lastYearSummary();
        if (sharedPeriod) {
            custMode = prodMode = staffMode = report.periodType();
            custYear = prodYear = staffYear = report.selectedYear();
            custFromDate = prodFromDate = staffFromDate = fromDate;
            custToDate = prodToDate = staffToDate = toDate;
        }
        var customers = statistics.customerSection(custMode, custYear, custFromDate, custToDate, custLimit);
        var products = statistics.productSection(prodMode, prodYear, prodFromDate, prodToDate, categoryId, prodLimit);
        var staff = statistics.staffSection(staffMode, staffYear, staffFromDate, staffToDate, staffLimit);
        var links = UriComponentsBuilder.fromPath(request.getContextPath() + "/manage/statistics");
        request.getParameterMap().forEach((name, values) -> {
            if (!"format".equals(name)) links.queryParam(name, (Object[]) values);
        });
        model.addAttribute("printUrl", dashboardUrl(links, "print"));
        model.addAttribute("pdfUrl", dashboardUrl(links, "pdf"));
        model.addAttribute("excelUrl", dashboardUrl(links, "xlsx"));

        if ("web".equals(format)) {
            model.addAttribute("sharedPeriod", sharedPeriod);
            model.addAttribute("periodLinks", java.util.Map.of(
                "MONTH", commonPeriodUrl(links, report.selectedYear(), "MONTH"),
                "QUARTER", commonPeriodUrl(links, report.selectedYear(), "QUARTER"),
                "YEAR", commonPeriodUrl(links, report.selectedYear(), "YEAR")
            ));
            model.addAttribute("lastYear", lastYear);
            model.addAttribute("custData", customers);
            model.addAttribute("prodData", products);
            model.addAttribute("staffData", staff);
            return "manage/statistics";
        }

        String category = categoryId == null ? "Tất cả danh mục" : categoryRepository.findById(categoryId)
            .map(com.lauriel.store.entity.Category::getCategoryName).orElse("Danh mục #" + categoryId);
        var snapshot = DashboardStatisticsExport.from(report, lastYear, customers, products, staff, category);
        if ("print".equals(format)) {
            model.addAttribute("dashboard", snapshot);
            model.addAttribute("charts", pdfExportService.dashboardCharts(snapshot));
            model.addAttribute("interactive", true);
            return "manage/statistics-dashboard-print";
        }

        boolean pdf = "pdf".equals(format);
        if (!pdf && !"xlsx".equals(format)) {
            throw new com.lauriel.store.exception.BadRequestException("Định dạng báo cáo không hợp lệ");
        }
        response.setContentType(pdf ? "application/pdf" :
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"statistics_dashboard_"
            + timestamp + "." + format + "\"");
        if (pdf) pdfExportService.exportDashboard(snapshot, response.getOutputStream());
        else exportService.exportDashboard(snapshot, response.getOutputStream());
        response.flushBuffer();
        return null;
    }

    private String dashboardUrl(UriComponentsBuilder path, String format) {
        return encodeDashboardUrl(path.cloneBuilder().queryParam("format", format));
    }

    private String commonPeriodUrl(UriComponentsBuilder path, int year, String mode) {
        return encodeDashboardUrl(path.cloneBuilder()
            .replaceQueryParam("sharedPeriod", true)
            .replaceQueryParam("periodType", mode)
            .replaceQueryParam("year", year)
            .replaceQueryParam("preset")
            .replaceQueryParam("fromDate", LocalDate.of(year, 1, 1))
            .replaceQueryParam("toDate", LocalDate.of(year, 12, 31)));
    }

    private String encodeDashboardUrl(UriComponentsBuilder path) {
        return path.build().encode().toUriString().replace("+", "%2B");
    }

    @GetMapping("/manage/statistics/sales")
    public String sales(
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "QUARTER") String periodType,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        addReport(model, "profit-loss", preset, fromDate, toDate, groupBy, year, periodType, "ALL", null, threshold, top);
        return "manage/statistics";
    }

    @GetMapping("/manage/statistics/products")
    public String products(
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        addReport(model, "products-quarter", preset, fromDate, toDate, groupBy, year, "QUARTER", "ALL", categoryId, threshold, top);
        return "manage/statistics";
    }

    @GetMapping("/manage/statistics/customers")
    public String customers(
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(required = false) Integer year,
        @RequestParam(defaultValue = "ALL") String customerPeriod,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        addReport(model, "customers", preset, fromDate, toDate, groupBy, year, "QUARTER", customerPeriod, null, threshold, top);
        return "manage/statistics";
    }

    @GetMapping("/manage/statistics/promotions")
    public String promotions(
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        return detail(model, "promotions", preset, fromDate, toDate, groupBy, threshold, top);
    }

    @GetMapping("/manage/statistics/inventory")
    public String inventory(
        @RequestParam(required = false) String preset,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required = false) String groupBy,
        @RequestParam(defaultValue = "5") int threshold,
        @RequestParam(defaultValue = "10") int top,
        Model model
    ) {
        return detail(model, "inventory", preset, fromDate, toDate, groupBy, threshold, top);
    }

    private String detail(
        Model model,
        String section,
        String preset,
        LocalDate fromDate,
        LocalDate toDate,
        String groupBy,
        int threshold,
        int top
    ) {
        model.addAttribute("section", section);
        model.addAttribute("tab", section);
        model.addAttribute("view", viewSupport);
        model.addAttribute("categories", categoryRepository != null
            ? categoryRepository.findByStatusOrderByCategoryNameAscCategoryIdAsc(ActiveStatus.ACTIVE)
            : List.of());
        model.addAttribute(
            "report",
            statistics.report(preset, fromDate, toDate, groupBy, threshold, top)
        );
        return "manage/statistics-detail";
    }

    private void addReport(
        Model model,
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
        model.addAttribute("tab", tab);
        model.addAttribute("section", tab);
        model.addAttribute("view", viewSupport);
        model.addAttribute("categories", categoryRepository != null
            ? categoryRepository.findByStatusOrderByCategoryNameAscCategoryIdAsc(ActiveStatus.ACTIVE)
            : List.of());
        model.addAttribute("selectedYear", year);
        model.addAttribute("periodType", periodType);
        model.addAttribute("customerPeriod", customerPeriod);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute(
            "report",
            statistics.report(
                tab,
                preset,
                fromDate,
                toDate,
                groupBy,
                year,
                periodType,
                customerPeriod,
                categoryId,
                threshold,
                top
            )
        );
    }
}
