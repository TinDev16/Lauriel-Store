package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.*;
import com.lauriel.store.entity.enums.*;
import com.lauriel.store.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/vouchers")
public class WebVoucherController {

    private final VoucherService vouchers;

    public WebVoucherController(VoucherService vouchers) {
        this.vouchers = vouchers;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ActiveStatus status,
        @RequestParam(required = false) DiscountType discountType
    ) {
        String query = "?tab=vouchers";
        if (page > 0) query += "&page=" + page;
        if (size != 12) query += "&size=" + size;
        if (keyword != null && !keyword.isBlank()) {
            query += "&keyword=" + java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8);
        }
        if (status != null) query += "&status=" + status.name();
        if (discountType != null) query += "&discountType=" + discountType.name();
        return "redirect:/admin/promotions/overview" + query;
    }

    @GetMapping("/new")
    public String createForm(Model m) {
        m.addAttribute(
            "form",
            new VoucherRequest(
                "",
                "",
                DiscountType.PERCENT,
                null,
                java.math.BigDecimal.ZERO,
                null,
                0,
                null,
                null,
                ActiveStatus.ACTIVE
            )
        );
        return form(m, null);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        var v = vouchers.detail(id);
        m.addAttribute(
            "form",
            new VoucherRequest(
                v.code(),
                v.voucherName(),
                v.discountType(),
                v.discountValue(),
                v.minOrderAmount(),
                v.maxDiscountAmount(),
                v.quantity(),
                v.startDate(),
                v.endDate(),
                v.status()
            )
        );
        return form(m, id);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") VoucherRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> vouchers.create(f), e)) return form(m, null);
        return WebActions.saved("/admin/promotions/overview?tab=vouchers", flash);
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") VoucherRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> vouchers.update(id, f), e)) return form(
            m,
            id
        );
        return WebActions.saved("/admin/promotions/overview?tab=vouchers", flash);
    }

    @PostMapping("/{id}/status")
    public String status(
        @PathVariable Long id,
        @Valid @ModelAttribute ProductStatusRequest f,
        BindingResult e,
        RedirectAttributes flash
    ) {
        if (e.hasErrors()) {
            flash.addFlashAttribute("errorMessage", "Trạng thái không hợp lệ.");
            return "redirect:/admin/promotions/overview?tab=vouchers";
        }
        return WebActions.action(
            () -> vouchers.updateStatus(id, f.status()),
            "/admin/promotions/overview?tab=vouchers",
            flash
        );
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model m) {
        var voucher = vouchers.detail(id);
        m.addAttribute("voucher", voucher);
        m.addAttribute("discountTypes", DiscountType.values());
        m.addAttribute("statuses", ActiveStatus.values());
        return "admin/vouchers/preview";
    }

    private String form(Model m, Long id) {
        m.addAttribute("id", id);
        m.addAttribute(
            "action",
            "/admin/vouchers" + (id == null ? "" : "/" + id)
        );
        return "admin/vouchers/form";
    }
}
