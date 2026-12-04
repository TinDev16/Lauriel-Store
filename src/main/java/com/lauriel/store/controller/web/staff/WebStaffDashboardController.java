package com.lauriel.store.controller.web.staff;

import com.lauriel.store.entity.enums.OrderStatus;
import com.lauriel.store.service.CustomerService;
import com.lauriel.store.service.DashboardService;
import com.lauriel.store.service.InventoryService;
import com.lauriel.store.service.OrderService;
import com.lauriel.store.service.PurchaseReceiptService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/staff")
public class WebStaffDashboardController {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final DashboardService dashboard;
    private final OrderService orders;
    private final InventoryService inventory;
    private final PurchaseReceiptService receipts;
    private final CustomerService customers;

    public WebStaffDashboardController(
        DashboardService dashboard,
        OrderService orders,
        InventoryService inventory,
        PurchaseReceiptService receipts,
        CustomerService customers
    ) {
        this.dashboard = dashboard;
        this.orders = orders;
        this.inventory = inventory;
        this.receipts = receipts;
        this.customers = customers;
    }

    @GetMapping({ "", "/", "/dashboard" })
    public String dashboard(Model model) {
        var today = LocalDate.now();
        var summary = dashboard.summary();
        var recentOrders = orders.staffList(0, 6, null, null, null, null, null);
        var pendingOrdersPage = orders.staffList(0, 5, null, OrderStatus.PENDING, null, null, null);
        var lowStockPage = inventory.list(0, 6, null, LOW_STOCK_THRESHOLD);
        var draftReceiptsPage = receipts.listDetailed(
            0,
            5,
            null,
            com.lauriel.store.entity.enums.PurchaseReceiptStatus.DRAFT,
            null,
            null
        );

        model.addAttribute("summary", summary);
        model.addAttribute("recentOrders", recentOrders.content());
        model.addAttribute("pendingOrdersList", pendingOrdersPage.content());
        model.addAttribute(
            "customerNames",
            customers.names(
                recentOrders.content().stream().map(o -> o.customerId()).toList()
            )
        );
        model.addAttribute("lowStockItems", lowStockPage.content());
        model.addAttribute("lowStockCount", lowStockPage.totalElements());
        model.addAttribute("draftReceiptsCount", draftReceiptsPage.totalElements());
        model.addAttribute(
            "todayFrom",
            today.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        );
        model.addAttribute(
            "todayTo",
            today.atTime(23, 59).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        );
        return "staff/dashboard";
    }
}
