package com.lauriel.store.controller.web;

import com.lauriel.store.dto.request.ProductStatusRequest;
import com.lauriel.store.dto.request.SizeRequest;
import com.lauriel.store.entity.enums.ActiveStatus;
import com.lauriel.store.exception.ResourceNotFoundException;
import com.lauriel.store.service.SizeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/manage/sizes")
public class WebSizeController {

    private final SizeService service;

    public WebSizeController(SizeService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model m) {
        m.addAttribute("items", service.list());
        return "manage/sizes/list";
    }

    @GetMapping("/new")
    public String createForm(Model m) {
        m.addAttribute("form", new SizeRequest(""));
        return form(m, null);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        var item = service.detail(id);
        m.addAttribute("form", new SizeRequest(item.sizeName()));
        return form(m, id);
    }

    @PostMapping
    public String create(
        @Valid @ModelAttribute("form") SizeRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> service.create(f), e)) return form(m, null);
        return WebActions.saved("/manage/sizes", flash);
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("form") SizeRequest f,
        BindingResult e,
        Model m,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(() -> service.update(id, f), e)) return form(
            m,
            id
        );
        return WebActions.saved("/manage/sizes", flash);
    }

    private String form(Model m, Long id) {
        m.addAttribute("action", "/manage/sizes" + (id == null ? "" : "/" + id));
        m.addAttribute("id", id);
        return "manage/sizes/form";
    }
}
