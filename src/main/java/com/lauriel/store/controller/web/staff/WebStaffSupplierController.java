package com.lauriel.store.controller.web.staff;

import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.service.PurchaseReceiptService;
import com.lauriel.store.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/staff/suppliers")
public class WebStaffSupplierController {

    private final SupplierService suppliers;
    private final PurchaseReceiptService receipts;

    public WebStaffSupplierController(SupplierService suppliers, PurchaseReceiptService receipts) {
        this.suppliers = suppliers;
        this.receipts = receipts;
    }

    @GetMapping
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        Model model
    ) {
        model.addAttribute("page", suppliers.list(page, size, keyword, ActiveStatus.ACTIVE));
        model.addAttribute("keyword", keyword);
        model.addAttribute("effectiveStatus", ActiveStatus.ACTIVE);
        model.addAttribute("activeCount", 0L);
        model.addAttribute("inactiveCount", 0L);
        return "manage/suppliers/list";
    }

    @GetMapping("/{id}")
    public String detail(
        @PathVariable Long id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        Model model
    ) {
        var supplier = suppliers.detail(id);
        model.addAttribute("supplier", supplier);
        model.addAttribute(
            "receiptsPage",
            receipts.listDetailed(page, size, supplier.supplierName(), null, null, null)
        );
        return "staff/suppliers/detail";
    }
}
