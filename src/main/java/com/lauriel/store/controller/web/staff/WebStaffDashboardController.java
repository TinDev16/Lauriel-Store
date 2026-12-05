package com.lauriel.store.controller.web.staff;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/staff")
public class WebStaffDashboardController {

    @GetMapping({ "", "/" })
    public String home() {
        return "redirect:/staff/orders";
    }
}
