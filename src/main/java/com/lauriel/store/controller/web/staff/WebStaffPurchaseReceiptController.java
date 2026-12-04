package com.lauriel.store.controller.web.staff;

import com.lauriel.store.controller.web.WebActions;
import com.lauriel.store.controller.web.WebPurchaseReceiptController.ReceiptProductItem;
import com.lauriel.store.dto.request.PurchaseReceiptCreateRequest;
import com.lauriel.store.dto.request.PurchaseReceiptDetailRequest;
import com.lauriel.store.dto.request.PurchaseReceiptItemUpdateRequest;
import com.lauriel.store.dto.response.PurchaseReceiptResponse;
import com.lauriel.store.entity.enums.PurchaseReceiptStatus;
import com.lauriel.store.security.StoreUserDetails;
import com.lauriel.store.service.InventoryService;
import com.lauriel.store.service.ProductService;
import com.lauriel.store.service.PurchaseReceiptService;
import com.lauriel.store.service.SupplierService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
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
@RequestMapping("/staff/purchase-receipts")
public class WebStaffPurchaseReceiptController {

    private final PurchaseReceiptService receipts;
    private final SupplierService suppliers;
    private final InventoryService inventory;
    private final ProductService products;

    public WebStaffPurchaseReceiptController(
        PurchaseReceiptService receipts,
        SupplierService suppliers,
        InventoryService inventory,
        ProductService products
    ) {
        this.receipts = receipts;
        this.suppliers = suppliers;
        this.inventory = inventory;
        this.products = products;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) PurchaseReceiptStatus status,
        @RequestParam(required = false) LocalDateTime from,
        @RequestParam(required = false) LocalDateTime to,
        Model model
    ) {
        var resultPage = receipts.listDetailed(page, size, keyword, status, from, to);
        var pageTotalAmount = resultPage
            .content()
            .stream()
            .map(r -> r.totalAmount() != null ? r.totalAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        boolean isCancelledTab = (status == PurchaseReceiptStatus.CANCELLED);
        long activeCount = receipts.countActive();
        long inactiveCount = receipts.countByStatus(PurchaseReceiptStatus.CANCELLED);

        model.addAttribute("page", resultPage);
        model.addAttribute("pageTotalAmount", pageTotalAmount);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("isCancelledTab", isCancelledTab);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("inactiveCount", inactiveCount);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "manage/purchase-receipts/list";
    }

    @GetMapping("/new")
    public String createForm(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) Long supplierId,
        Model model
    ) {
        model.addAttribute("form", new PurchaseReceiptCreateRequest(supplierId));
        return form(page, size, model);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") PurchaseReceiptCreateRequest request,
        BindingResult errors,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @AuthenticationPrincipal StoreUserDetails actor,
        Model model,
        RedirectAttributes flash
    ) {
        if (errors.hasErrors()) return form(page, size, model);
        var result = new PurchaseReceiptResponse[1];
        if (!WebActions.save(() -> result[0] = receipts.create(request, actor.getUserId()), errors)) {
            return form(page, size, model);
        }
        return WebActions.saved("/staff/purchase-receipts/" + result[0].receiptId(), flash);
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new PurchaseReceiptDetailRequest(null, null, null));
        }
        return detailModel(id, model);
    }

    @GetMapping("/{id}/preview")
    public String preview(@PathVariable Long id, Model model) {
        model.addAttribute("receipt", receipts.detail(id));
        return "manage/purchase-receipts/preview";
    }

    @PostMapping("/{id}/items")
    public String add(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") PurchaseReceiptDetailRequest request,
        BindingResult errors,
        Model model,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> receipts.addItem(id, request), errors)) {
            return detailModel(id, model);
        }
        return WebActions.saved("/staff/purchase-receipts/" + id, flash);
    }

    @PostMapping("/{id}/items/{variantId}")
    public String update(
        @PathVariable Long id,
        @PathVariable Long variantId,
        @Valid @ModelAttribute PurchaseReceiptItemUpdateRequest request,
        BindingResult errors,
        RedirectAttributes flash
    ) {
        if (errors.hasErrors()) {
            flash.addFlashAttribute("errorMessage", "Số lượng và đơn giá phải là số dương hợp lệ.");
            return "redirect:/staff/purchase-receipts/" + id;
        }
        return WebActions.action(
            () -> receipts.updateItem(id, variantId, request),
            "/staff/purchase-receipts/" + id,
            flash
        );
    }

    @PostMapping("/{id}/items/{variantId}/remove")
    public String remove(
        @PathVariable Long id,
        @PathVariable Long variantId,
        RedirectAttributes flash
    ) {
        return WebActions.action(
            () -> receipts.deleteItem(id, variantId),
            "/staff/purchase-receipts/" + id,
            flash
        );
    }

    @PostMapping("/{id}/complete")
    public String complete(
        @PathVariable Long id,
        @RequestParam(required = false) String redirect,
        @RequestHeader(value = "Referer", required = false) String referer,
        @AuthenticationPrincipal StoreUserDetails actor,
        RedirectAttributes flash
    ) {
        String target = resolveRedirect(redirect, referer, "/staff/purchase-receipts/" + id);
        return WebActions.action(
            () -> receipts.complete(id, actor.getUserId()),
            target,
            flash
        );
    }

    @PostMapping("/{id}/cancel")
    public String cancel(
        @PathVariable Long id,
        @RequestParam(required = false) String redirect,
        @RequestHeader(value = "Referer", required = false) String referer,
        RedirectAttributes flash
    ) {
        String target = resolveRedirect(redirect, referer, "/staff/purchase-receipts/" + id);
        return WebActions.action(
            () -> receipts.cancel(id),
            target,
            flash
        );
    }

    private String resolveRedirect(String redirect, String referer, String fallback) {
        if (redirect != null && !redirect.isBlank() && redirect.startsWith("/staff")) {
            return redirect;
        }
        if (referer != null && !referer.isBlank()) {
            try {
                var uri = java.net.URI.create(referer);
                String path = uri.getPath();
                if (path != null && path.startsWith("/staff")) {
                    String query = uri.getQuery();
                    return path + (query != null ? "?" + query : "");
                }
            } catch (Exception ignored) {
            }
        }
        return fallback;
    }

    private String detailModel(Long id, Model model) {
        model.addAttribute("receipt", receipts.detail(id));
        var variants = inventory.selectableVariants();
        var allProducts = products.listAll();
        var productMap = new LinkedHashMap<Long, ReceiptProductItem>();
        for (var p : allProducts) {
            productMap.put(p.getProductId(), new ReceiptProductItem(p.getProductId(), p.getProductName(), p.getPrice()));
        }
        model.addAttribute("receiptProducts", productMap);
        model.addAttribute("variants", variants);
        return "manage/purchase-receipts/detail";
    }

    private String form(int page, int size, Model model) {
        model.addAttribute("page", suppliers.list(page, size, null, com.lauriel.store.entity.enums.ActiveStatus.ACTIVE));
        return "manage/purchase-receipts/form";
    }
}
