package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.*;
import com.lauriel.store.entity.enums.*;
import com.lauriel.store.service.PromotionCampaignService;
import com.lauriel.store.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manage/vouchers")
public class WebVoucherController {

    private final VoucherService vouchers;
    private final PromotionCampaignService campaignService;

    public WebVoucherController(VoucherService vouchers, PromotionCampaignService campaignService) {
        this.vouchers = vouchers;
        this.campaignService = campaignService;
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
        return "redirect:/manage/promotions/overview" + query;
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long campaignId, Model m) {
        var campaign = campaignService.findOptional(campaignId);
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
                campaign != null ? campaign.getCreatedDate() : null,
                campaign != null ? campaign.getEndDate() : null,
                ActiveStatus.ACTIVE,
                0,
                java.math.BigDecimal.ZERO,
                1,
                Boolean.FALSE
            )
        );
        m.addAttribute("selectedCampaignId", campaignId);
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
                v.status(),
                v.minCompletedOrders(),
                v.minTotalSpent(),
                v.maxUsagePerCustomer(),
                v.newCustomerOnly()
            )
        );
        m.addAttribute("selectedCampaignId", campaignService.getVoucherCampaignId(id));
        return form(m, id);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") VoucherRequest f,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes flash
    ) {
        var holder = new com.lauriel.store.dto.response.VoucherResponse[1];
        if (!WebActions.save(() -> { holder[0] = vouchers.create(f); }, e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, null);
        }
        if (holder[0] != null && campaignId != null) {
            campaignService.assignToVoucher(holder[0].voucherId(), campaignId);
        }
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=vouchers" + q, flash);
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") VoucherRequest f,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> vouchers.update(id, f), e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, id);
        }
        campaignService.assignToVoucher(id, campaignId);
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=vouchers" + q, flash);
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
            return "redirect:/manage/promotions/overview?tab=vouchers";
        }
        return WebActions.action(
            () -> vouchers.updateStatus(id, f.status()),
            "/manage/promotions/overview?tab=vouchers",
            flash
        );
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model m) {
        var voucher = vouchers.detail(id);
        m.addAttribute("voucher", voucher);
        m.addAttribute("discountTypes", DiscountType.values());
        m.addAttribute("statuses", ActiveStatus.values());
        return "manage/vouchers/preview";
    }

    private String form(Model m, Long id) {
        m.addAttribute("id", id);
        m.addAttribute(
            "action",
            "/manage/vouchers" + (id == null ? "" : "/" + id)
        );
        return "manage/vouchers/form";
    }
}
