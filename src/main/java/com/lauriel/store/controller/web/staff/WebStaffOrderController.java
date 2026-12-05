package com.lauriel.store.controller.web.staff;

import com.lauriel.store.controller.web.WebActions;
import com.lauriel.store.dto.request.OrderStatusRequest;
import com.lauriel.store.entity.enums.OrderStatus;
import com.lauriel.store.security.StoreUserDetails;
import com.lauriel.store.service.CustomerService;
import com.lauriel.store.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff/orders")
public class WebStaffOrderController {

    private final OrderService orders;
    private final CustomerService customers;

    public WebStaffOrderController(OrderService orders, CustomerService customers) {
        this.orders = orders;
        this.customers = customers;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) OrderStatus status,
        @RequestParam(required = false) LocalDateTime from,
        @RequestParam(required = false) LocalDateTime to,
        @RequestParam(required = false) Long customerId,
        HttpServletRequest request,
        Model model
    ) {
        String[] rules = request.getParameterValues("rule");
        model.addAttribute("advancedRules", rules);
        var result = orders.staffList(page, size, keyword, status, from, to, customerId, rules);
        var pageTotalAmount = result
            .content()
            .stream()
            .map(o -> o.finalAmount() != null ? o.finalAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("page", result);
        model.addAttribute("pageTotalAmount", pageTotalAmount);
        model.addAttribute(
            "customerNames",
            customers.names(result.content().stream().map(o -> o.customerId()).toList())
        );
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("customerId", customerId);
        if (customerId != null) {
            try {
                model.addAttribute("filterCustomer", customers.detail(customerId));
            } catch (Exception ignored) {
            }
        }
        return "manage/orders/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var order = orders.staffDetail(id);
        model.addAttribute("order", order);
        model.addAttribute("customer", customers.detail(order.customerId()));
        model.addAttribute("transitions", orders.allowedStaffTransitions(order.status()));
        return "manage/orders/detail";
    }

    @GetMapping("/{id}/print")
    public String print(@PathVariable Long id, Model model) {
        var order = orders.staffDetail(id);
        model.addAttribute("order", order);
        model.addAttribute("customer", customers.detail(order.customerId()));
        return "staff/orders/print";
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model model) {
        var order = orders.staffDetail(id);
        model.addAttribute("order", order);
        model.addAttribute("customer", customers.detail(order.customerId()));
        model.addAttribute("transitions", orders.allowedStaffTransitions(order.status()));
        return "manage/orders/preview";
    }

    @PostMapping("/{id}/status")
    public Object status(
        @PathVariable Long id,
        @Valid @ModelAttribute OrderStatusRequest form,
        BindingResult errors,
        @AuthenticationPrincipal StoreUserDetails actor,
        @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
        RedirectAttributes flash
    ) {
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            if (errors.hasErrors()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Trạng thái không hợp lệ."));
            }
            try {
                var updated = orders.updateStatus(id, form.status(), actor.getUserId());
                return ResponseEntity.ok(
                    Map.of(
                        "success", true,
                        "message", "Đã cập nhật trạng thái đơn hàng thành công.",
                        "status", updated.status().name()
                    )
                );
            } catch (Exception e) {
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
            }
        }
        if (errors.hasErrors()) {
            flash.addFlashAttribute("errorMessage", "Trạng thái không hợp lệ.");
            return "redirect:/staff/orders/" + id;
        }
        return WebActions.action(
            () -> orders.updateStatus(id, form.status(), actor.getUserId()),
            "/staff/orders/" + id,
            flash
        );
    }
}
