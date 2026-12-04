package com.lauriel.store.controller.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final int adminPort;
    private final int storefrontPort;

    public LoginController(
        @Value("${app.admin.port:8080}") int adminPort,
        @Value("${app.storefront.port:8081}") int storefrontPort
    ) {
        this.adminPort = adminPort;
        this.storefrontPort = storefrontPort;
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model) {
        int localPort = request.getLocalPort();
        model.addAttribute("currentPort", localPort);
        model.addAttribute("adminPort", adminPort);
        model.addAttribute("storefrontPort", storefrontPort);
        model.addAttribute("serverName", request.getServerName());
        model.addAttribute("isAdminPort", localPort == adminPort);
        return "auth/login";
    }

    @GetMapping("/")
    public String root(HttpServletRequest request, Authentication auth) {
        if (request.getLocalPort() != adminPort) {
            return "redirect:/shop";
        }
        if (auth != null) {
            boolean isStaff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));
            if (isStaff) {
                return "redirect:/staff/dashboard";
            }
            boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
            if (isSuperAdmin) {
                return "redirect:/manage/accounts";
            }
        }
        return "redirect:/manage";
    }
}
