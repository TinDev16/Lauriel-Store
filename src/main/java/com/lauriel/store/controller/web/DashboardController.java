package com.lauriel.store.controller.web;

import com.lauriel.store.service.DashboardService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboard;

    public DashboardController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping({ "/manage", "/manage/dashboard" })
    public String dashboard(Authentication auth, Model model) {
        boolean isSuperAdmin = auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        if (isSuperAdmin) {
            return "redirect:/manage/accounts";
        }
        var today = LocalDate.now();
        model.addAttribute("summary", dashboard.summary());
        model.addAttribute(
            "todayFrom",
            today.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        );
        model.addAttribute(
            "todayTo",
            today.atTime(23, 59).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        );
        return "manage/dashboard";
    }
}
