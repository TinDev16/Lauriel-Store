package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.*;
import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.service.OrderPromotionService;
import com.lauriel.store.service.PromotionCampaignService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manage/order-promotions")
public class WebOrderPromotionController {

    private final OrderPromotionService service;
    private final PromotionCampaignService campaignService;

    public WebOrderPromotionController(OrderPromotionService service, PromotionCampaignService campaignService) {
        this.service = service;
        this.campaignService = campaignService;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) ActiveStatus status
    ) {
        String query = "?tab=order-promotions";
        if (page > 0) query += "&page=" + page;
        if (size != 12) query += "&size=" + size;
        if (keyword != null && !keyword.isBlank()) {
            query += "&keyword=" + java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8);
        }
        if (status != null) query += "&status=" + status.name();
        return "redirect:/manage/promotions/overview" + query;
    }

    @GetMapping("/new")
    public String create(@RequestParam(required = false) Long campaignId, Model m) {
        var campaign = campaignService.findOptional(campaignId);
        m.addAttribute(
            "form",
            new OrderPromotionRequest(
                "",
                null,
                null,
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
        var v = service.detail(id);
        m.addAttribute(
            "form",
            new OrderPromotionRequest(
                v.promotionName(),
                v.description(),
                v.minOrderAmount(),
                v.discountPercent(),
                v.maxDiscountAmount(),
                v.startDate(),
                v.endDate(),
                v.status(),
                v.additionalTiers()
            )
        );
        m.addAttribute("selectedCampaignId", campaignService.getOrderPromotionCampaignId(id));
        return form(m, id);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") OrderPromotionRequest r,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes f
    ) {
        var holder = new com.lauriel.store.dto.response.OrderPromotionResponse[1];
        if (!WebActions.save(() -> { holder[0] = service.create(r); }, e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, null);
        }
        if (holder[0] != null && campaignId != null) {
            campaignService.assignToOrderPromotion(holder[0].orderPromotionId(), campaignId);
        }
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=order-promotions" + q, f);
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") OrderPromotionRequest r,
        BindingResult e,
        @RequestParam(required = false) Long campaignId,
        Model m,
        RedirectAttributes f
    ) {
        if (!WebActions.save(() -> service.update(id, r), e)) {
            m.addAttribute("selectedCampaignId", campaignId);
            return form(m, id);
        }
        campaignService.assignToOrderPromotion(id, campaignId);
        String q = campaignId != null ? "&campaignId=" + campaignId : "";
        return WebActions.saved("/manage/promotions/overview?tab=order-promotions" + q, f);
    }

    @PostMapping("/{id}/status")
    public String status(
        @PathVariable Long id,
        @RequestParam ActiveStatus status,
        RedirectAttributes f
    ) {
        return WebActions.action(
            () -> service.updateStatus(id, status),
            "/manage/promotions/overview?tab=order-promotions",
            f
        );
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model m) {
        var orderPromotion = service.detail(id);
        m.addAttribute("orderPromotion", orderPromotion);
        m.addAttribute("selectedCampaignId", campaignService.getOrderPromotionCampaignId(id));
        m.addAttribute("statuses", ActiveStatus.values());
        return "manage/order-promotions/preview";
    }

    private String form(Model m, Long id) {
        m.addAttribute("id", id);
        m.addAttribute(
            "action",
            "/manage/order-promotions" + (id == null ? "" : "/" + id)
        );
        return "manage/order-promotions/form";
    }
}
