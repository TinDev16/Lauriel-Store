package com.lauriel.store.controller.web.staff;

import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.service.CategoryService;
import com.lauriel.store.service.InventoryService;
import com.lauriel.store.service.ProductService;
import com.lauriel.store.service.ProductVariantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/staff/products")
public class WebStaffProductController {

    private final ProductService products;
    private final ProductVariantService variants;
    private final CategoryService categories;
    private final InventoryService inventory;

    public WebStaffProductController(
        ProductService products,
        ProductVariantService variants,
        CategoryService categories,
        InventoryService inventory
    ) {
        this.products = products;
        this.variants = variants;
        this.categories = categories;
        this.inventory = inventory;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long categoryId,
        Model model
    ) {
        var result = products.listAdmin(page, size, keyword, categoryId, ActiveStatus.ACTIVE);
        var metrics = variants.metrics(
            result.content().stream().map(p -> p.productId()).toList()
        );
        model.addAttribute("page", result);
        model.addAttribute("counts", metrics.attributeCounts());
        model.addAttribute("stockTotals", metrics.stockTotals());
        model.addAttribute("categories", categories.listActive());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("effectiveStatus", ActiveStatus.ACTIVE);
        model.addAttribute("activeCount", 0L);
        model.addAttribute("inactiveCount", 0L);
        return "manage/products/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var product = products.getById(id);
        var inventoryDetail = inventory.productDetail(id);
        model.addAttribute("product", product);
        model.addAttribute("variants", inventoryDetail.variants());
        model.addAttribute("inventoryDetail", inventoryDetail);
        return "staff/products/detail";
    }
}
