package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.*;
import com.lauriel.store.entity.enums.*;
import com.lauriel.store.service.CategoryService;
import com.lauriel.store.service.MarketingOverviewService;
import com.lauriel.store.service.OrderPromotionService;
import com.lauriel.store.service.PromotionCampaignService;
import com.lauriel.store.service.PromotionService;
import com.lauriel.store.service.VoucherService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manage/promotions")
public class WebPromotionController {

    private final PromotionService promotions;
    private final CategoryService categories;
    private final MarketingOverviewService marketingOverview;
    private final VoucherService vouchers;
    private final OrderPromotionService orderPromotions;
    private final PromotionCampaignService campaignService;

    public WebPromotionController(
        PromotionService promotions,
        CategoryService categories,
        MarketingOverviewService marketingOverview,
        VoucherService vouchers,
        OrderPromotionService orderPromotions,
        PromotionCampaignService campaignService
    ) {
        this.promotions = promotions;
        this.categories = categories;
        this.marketingOverview = marketingOverview;
        this.vouchers = vouchers;
        this.orderPromotions = orderPromotions;
        this.campaignService = campaignService;
    }

    @GetMapping("/overview")
    public String overview(
        @RequestParam(defaultValue = "promotions") String tab,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ActiveStatus status,
        @RequestParam(required = false) DiscountType discountType,
        @RequestParam(required = false) String timeFilter,
        @RequestParam(required = false) Long campaignId,
        Model m
    ) {
        if (tab == null || tab.isBlank() || "overview".equalsIgnoreCase(tab)) {
            tab = "promotions";
        }
        var overviewData = marketingOverview.getOverview();
        var campaignList = campaignService.listAll();
        var selectedCampaign = campaignId != null
            ? campaignList.stream().filter(c -> c.getCampaignId().equals(campaignId)).findFirst().orElse(null)
            : null;
        Long effectiveCampaignId = selectedCampaign != null ? selectedCampaign.getCampaignId() : null;

        m.addAttribute("overview", overviewData);
        m.addAttribute("campaigns", campaignList);
        m.addAttribute("selectedCampaignId", effectiveCampaignId);
        m.addAttribute("selectedCampaign", selectedCampaign);
        m.addAttribute("promoTabCount", effectiveCampaignId != null
            ? promotions.list(0, 1, false, null, null, null, effectiveCampaignId).totalElements()
            : overviewData.activeProductPromotionsCount());
        m.addAttribute("voucherTabCount", effectiveCampaignId != null
            ? vouchers.list(0, 1, null, null, null, null, effectiveCampaignId).totalElements()
            : overviewData.activeVouchersCount());
        m.addAttribute("orderPromoTabCount", effectiveCampaignId != null
            ? orderPromotions.list(0, 1, null, null, null, effectiveCampaignId).totalElements()
            : overviewData.activeOrderPromotionsCount());
        m.addAttribute("currentTab", tab);
        m.addAttribute("statuses", ActiveStatus.values());
        m.addAttribute("discountTypes", DiscountType.values());
        m.addAttribute("keyword", keyword);
        m.addAttribute("status", status);
        m.addAttribute("discountType", discountType);
        m.addAttribute("timeFilter", timeFilter);

        if ("promotions".equalsIgnoreCase(tab)) {
            m.addAttribute(
                "page",
                promotions.list(page, size, false, keyword, status, timeFilter, effectiveCampaignId)
            );
        } else if ("vouchers".equalsIgnoreCase(tab)) {
            m.addAttribute(
                "page",
                vouchers.list(page, size, keyword, status, discountType, timeFilter, effectiveCampaignId)
            );
        } else if ("order-promotions".equalsIgnoreCase(tab)) {
            m.addAttribute(
                "page",
                orderPromotions.list(page, size, keyword, status, timeFilter, effectiveCampaignId)
            );
        }
        return "manage/promotions/overview";
    }

    @PostMapping("/campaigns/save")
    public String saveCampaign(
        @RequestParam(required = false) Long campaignId,
        @RequestParam(required = false) String code,
        @RequestParam String name,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
        @RequestParam(defaultValue = "ACTIVE") ActiveStatus status,
        @RequestParam(defaultValue = "promotions") String tab,
        RedirectAttributes flash
    ) {
        try {
            var saved = campaignService.save(campaignId, code, name, createdDate, endDate, status);
            flash.addFlashAttribute("successMessage",
                (campaignId == null ? "Đã tạo" : "Đã cập nhật") + " chương trình khuyến mãi \"" + saved.getName() + "\".");
            return "redirect:/manage/promotions/overview?tab=" + tab + "&campaignId=" + saved.getCampaignId();
        } catch (Exception ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/manage/promotions/overview?tab=" + tab + (campaignId != null ? "&campaignId=" + campaignId : "");
        }
    }

    @PostMapping("/campaigns/{id}/delete")
    public String deleteCampaign(
        @PathVariable Long id,
        @RequestParam(defaultValue = "promotions") String tab,
        RedirectAttributes flash
    ) {
        try {
            campaignService.delete(id);
            flash.addFlashAttribute("successMessage", "Đã xóa chương trình khuyến mãi.");
        } catch (Exception ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/manage/promotions/overview?tab=" + tab;
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model m) {
        var promo = promotions.detail(id);
        var productList = promotions.allProducts(id);
        m.addAttribute("promotion", promo);
        m.addAttribute("products", productList);
        m.addAttribute("totalProducts", productList.size());
        return "manage/promotions/preview";
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ActiveStatus status
    ) {
        String query = "?tab=promotions";
        if (page > 0) query += "&page=" + page;
        if (size != 12) query += "&size=" + size;
        if (keyword != null && !keyword.isBlank()) {
            query += "&keyword=" + java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8);
        }
        if (status != null) query += "&status=" + status.name();
        return "redirect:/manage/promotions/overview" + query;
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long campaignId, Model m) {
        var campaign = campaignService.findOptional(campaignId);
        m.addAttribute(
            "form",
            new PromotionRequest(
                "",
                null,
                null,
                campaign != null ? campaign.getCreatedDate() : null,
                campaign != null ? campaign.getEndDate() : null,
                ActiveStatus.ACTIVE,
                java.util.List.of()
            )
        );
        m.addAttribute("selectedCampaignId", campaignId);
        return form(m, null);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        var v = promotions.detail(id);
        m.addAttribute(
            "form",
            new PromotionRequest(
                v.promotionName(),
                v.description(),
                v.discountPercent().signum() == 0 ? null : v.discountPercent(),
                v.startDate(),
                v.endDate(),
                v.status(),
                v.categoryRates()
            )
        );
        m.addAttribute("selectedCampaignId", campaignService.getPromotionCampaignId(id));
        return form(m, id);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") PromotionRequest f,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes flash
    ) {
        var holder = new com.lauriel.store.dto.response.PromotionResponse[1];
        if (!WebActions.save(() -> { holder[0] = promotions.create(f); }, e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, null);
        }
        if (holder[0] != null && campaignId != null) {
            campaignService.assignToPromotion(holder[0].promotionId(), campaignId);
        }
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=promotions" + q, flash);
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") PromotionRequest f,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> promotions.update(id, f), e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, id);
        }
        campaignService.assignToPromotion(id, campaignId);
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=promotions" + q, flash);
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
            return "redirect:/manage/promotions/overview?tab=promotions";
        }
        return WebActions.action(
            () -> promotions.updateStatus(id, f.status()),
            "/manage/promotions/overview?tab=promotions",
            flash
        );
    }

    private String form(Model m, Long id) {
        m.addAttribute("id", id);
        m.addAttribute("categories", categories.listAdmin());
        m.addAttribute(
            "action",
            "/manage/promotions" + (id == null ? "" : "/" + id)
        );
        return "manage/promotions/form";
    }

    @GetMapping("/{id}/products")
    public String products(
        @PathVariable Long id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ActiveStatus status,
        @RequestParam(required = false) String candidateKeyword,
        @RequestParam(required = false) Long categoryId,
        Model m
    ) {
        var promotion = promotions.detail(id);
        var now = java.time.LocalDateTime.now();
        boolean enabled = promotion.status() == ActiveStatus.ACTIVE;
        m.addAttribute("promotion", promotion);
        m.addAttribute(
            "promotionActive",
            enabled &&
                !promotion.startDate().isAfter(now) &&
                !promotion.endDate().isBefore(now)
        );
        m.addAttribute("promotionExpired", promotion.endDate().isBefore(now));
        m.addAttribute(
            "promotionPending",
            enabled && promotion.startDate().isAfter(now)
        );
        m.addAttribute(
            "page",
            promotions.products(id, page, size, keyword, status)
        );
        m.addAttribute(
            "selectableProducts",
            promotions.selectableProducts(id, candidateKeyword, categoryId)
        );
        m.addAttribute("categories", categories.listActive());
        m.addAttribute("keyword", keyword);
        m.addAttribute("status", status);
        m.addAttribute("candidateKeyword", candidateKeyword);
        m.addAttribute("categoryId", categoryId);
        return "manage/promotions/products";
    }

    @PostMapping("/{id}/products")
    public String addProduct(
        @PathVariable Long id,
        @RequestParam(required = false) Long productId,
        @RequestParam(required = false) java.util.List<Long> productIds,
        @RequestParam(required = false) Long categoryId,
        RedirectAttributes flash
    ) {
        var selected = new java.util.ArrayList<Long>();
        if (productIds != null) selected.addAll(productIds);
        if (productId != null) selected.add(productId);
        String redirect =
            "/manage/promotions/" +
            id +
            "/products" +
            (categoryId == null ? "" : "?categoryId=" + categoryId);
        return WebActions.action(
            () -> promotions.addProducts(id, selected),
            redirect,
            flash
        );
    }

    @GetMapping("/{id}/products/{productId}/variants")
    public String variantScope(
        @PathVariable Long id,
        @PathVariable Long productId,
        Model model
    ) {
        model.addAttribute("scope", promotions.variantScope(id, productId));
        return "manage/promotions/variant-scope";
    }

    @PostMapping("/{id}/products/{productId}/variants")
    public String saveVariantScope(
        @PathVariable Long id,
        @PathVariable Long productId,
        @RequestParam(defaultValue = "ALL") String scope,
        @RequestParam(required = false) java.util.List<Long> variantIds,
        RedirectAttributes flash
    ) {
        return WebActions.action(
            () ->
                promotions.configureVariantScope(
                    id,
                    productId,
                    "ALL".equalsIgnoreCase(scope),
                    variantIds
                ),
            "/manage/promotions/" + id + "/products/" + productId + "/variants",
            flash
        );
    }

    @PostMapping("/{id}/products/{productId}/remove")
    public String removeProduct(
        @PathVariable Long id,
        @PathVariable Long productId,
        RedirectAttributes flash
    ) {
        return WebActions.action(
            () -> promotions.removeProduct(id, productId),
            "/manage/promotions/" + id + "/products",
            flash
        );
    }
}
