package com.lauriel.store.controller.web.staff;

import com.lauriel.store.entity.enums.UserStatus;
import com.lauriel.store.service.CustomerService;
import com.lauriel.store.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/staff/customers")
public class WebStaffCustomerController {

    private final CustomerService customers;
    private final OrderService orders;

    public WebStaffCustomerController(CustomerService customers, OrderService orders) {
        this.customers = customers;
        this.orders = orders;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        Model model
    ) {
        model.addAttribute("page", customers.list(page, size, keyword, UserStatus.ACTIVE));
        model.addAttribute("keyword", keyword);
        model.addAttribute("effectiveStatus", UserStatus.ACTIVE);
        model.addAttribute("activeCount", 0L);
        model.addAttribute("inactiveCount", 0L);
        return "manage/customers/list";
    }

    @GetMapping("/{id}")
    public String detail(
        @PathVariable Long id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        Model model
    ) {
        model.addAttribute("customer", customers.detail(id));
        model.addAttribute("ordersPage", orders.staffList(page, size, null, null, null, null, id));
        return "staff/customers/detail";
    }
}
