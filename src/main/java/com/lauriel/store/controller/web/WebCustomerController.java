package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.AccountStatusRequest;
import com.lauriel.store.dto.request.CustomerRequest;
import com.lauriel.store.entity.enums.UserStatus;
import com.lauriel.store.service.CustomerExcelExportService;
import com.lauriel.store.service.CustomerService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebCustomerController {

    private final CustomerService customers;
    private final CustomerExcelExportService exportService;

    public WebCustomerController(
        CustomerService customers,
        CustomerExcelExportService exportService
    ) {
        this.customers = customers;
        this.exportService = exportService;
    }

    @GetMapping("/manage/customers/export.xlsx")
    public void exportExcel(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) com.lauriel.store.entity.enums.UserStatus status,
        HttpServletResponse response
    ) throws IOException {
        com.lauriel.store.entity.enums.UserStatus effectiveStatus =
            (status != null) ? status : com.lauriel.store.entity.enums.UserStatus.ACTIVE;
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
            .format(LocalDateTime.now());
        String filename = "customers_" + timestamp + ".xlsx";

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"" + filename + "\""
        );
        exportService.exportCustomers(keyword, effectiveStatus, response.getOutputStream());
        response.flushBuffer();
    }

    @GetMapping("/manage/customers")
    public String list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        @RequestParam(
            required = false
        ) com.lauriel.store.entity.enums.UserStatus status,
        Model m
    ) {
        com.lauriel.store.entity.enums.UserStatus effectiveStatus =
            (status != null) ? status : com.lauriel.store.entity.enums.UserStatus.ACTIVE;
        m.addAttribute("page", customers.list(page, size, keyword, effectiveStatus));
        m.addAttribute("keyword", keyword);
        m.addAttribute("status", status);
        m.addAttribute("effectiveStatus", effectiveStatus);
        m.addAttribute("activeCount", customers.countByStatus(com.lauriel.store.entity.enums.UserStatus.ACTIVE));
        m.addAttribute("inactiveCount", customers.countByStatus(com.lauriel.store.entity.enums.UserStatus.INACTIVE));
        return "manage/customers/list";
    }

    @GetMapping("/manage/customers/inactive")
    public String listInactive(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size,
        @RequestParam(required = false) String keyword,
        Model m
    ) {
        return list(page, size, keyword, UserStatus.INACTIVE, m);
    }

    @GetMapping("/manage/customers/new")
    public String createForm(Model m) {
        m.addAttribute(
            "form",
            new CustomerRequest("", null, null, null, UserStatus.ACTIVE)
        );
        return form(m, null);
    }

    @GetMapping("/manage/customers/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        var c = customers.detail(id);
        m.addAttribute(
            "form",
            new CustomerRequest(
                c.fullName(),
                c.phone(),
                c.email(),
                c.address(),
                c.status() != null ? c.status() : UserStatus.ACTIVE
            )
        );
        return form(m, id);
    }

    @PostMapping("/manage/customers")
    public String create(
        @Valid @ModelAttribute("form") CustomerRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> customers.create(f), e)) return form(
            m,
            null
        );
        return WebActions.saved("/manage/customers", flash);
    }

    @PostMapping("/manage/customers/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") CustomerRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> customers.update(id, f), e)) return form(
            m,
            id
        );
        return WebActions.saved("/manage/customers", flash);
    }

    @PostMapping("/manage/customers/{id}/status")
    public String status(
        @PathVariable Long id,
        @Valid @ModelAttribute AccountStatusRequest f,
        BindingResult e,
        @RequestParam(required = false) String returnUrl,
        RedirectAttributes flash
    ) {
        if (e.hasErrors()) {
            flash.addFlashAttribute("errorMessage", "Trạng thái không hợp lệ.");
            return "redirect:/manage/customers";
        }
        String redirect = (returnUrl != null && returnUrl.startsWith("/manage/customers"))
            ? returnUrl
            : "/manage/customers";
        return WebActions.action(
            () -> customers.updateStatus(id, f.status()),
            redirect,
            flash
        );
    }

    private String form(Model m, Long id) {
        m.addAttribute("id", id);
        m.addAttribute(
            "action",
            "/manage/customers" + (id == null ? "" : "/" + id)
        );
        return "manage/customers/form";
    }
}
