package com.lauriel.store.controller.web.staff;

import com.lauriel.store.controller.web.WebActions;
import com.lauriel.store.security.StoreUserDetails;
import com.lauriel.store.service.AccountManagementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/staff/profile")
public class WebStaffProfileController {

    public record StaffProfileForm(
        @NotBlank(message = "Họ và tên không được để trống.")
        @Size(max = 150, message = "Họ và tên tối đa 150 ký tự.")
        String fullName,
        @Email(message = "Email không hợp lệ.")
        @Size(max = 150, message = "Email tối đa 150 ký tự.")
        String email,
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự.")
        String phone
    ) {}

    public record StaffPasswordForm(
        @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại.")
        String currentPassword,
        @NotBlank(message = "Vui lòng nhập mật khẩu mới.")
        @Size(min = 8, max = 72, message = "Mật khẩu mới phải từ 8 đến 72 ký tự.")
        String newPassword,
        @NotBlank(message = "Vui lòng xác nhận mật khẩu mới.")
        String confirmPassword
    ) {}

    private final AccountManagementService accounts;

    public WebStaffProfileController(AccountManagementService accounts) {
        this.accounts = accounts;
    }

    @GetMapping
    public String profile(@AuthenticationPrincipal StoreUserDetails actor, Model model) {
        var account = accounts.get(actor.getUserId());
        model.addAttribute("account", account);
        if (!model.containsAttribute("form")) {
            model.addAttribute(
                "form",
                new StaffProfileForm(account.fullName(), account.email(), account.phone())
            );
        }
        return "staff/profile/index";
    }

    @PostMapping
    public String updateProfile(
        @AuthenticationPrincipal StoreUserDetails actor,
        @Valid @ModelAttribute("form") StaffProfileForm form,
        BindingResult errors,
        Model model,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(
            () -> accounts.updateOwnProfile(actor.getUserId(), form.fullName(), form.email(), form.phone()),
            errors
        )) {
            model.addAttribute("account", accounts.get(actor.getUserId()));
            return "staff/profile/index";
        }
        flash.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ cá nhân.");
        return "redirect:/staff/profile";
    }

    @GetMapping("/change-password")
    public String changePasswordForm(Model model) {
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new StaffPasswordForm("", "", ""));
        }
        return "staff/profile/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(
        @AuthenticationPrincipal StoreUserDetails actor,
        @Valid @ModelAttribute("passwordForm") StaffPasswordForm form,
        BindingResult errors,
        RedirectAttributes flash
    ) {
        if (!WebActions.save(
            () -> accounts.changeOwnPassword(
                actor.getUserId(),
                form.currentPassword(),
                form.newPassword(),
                form.confirmPassword()
            ),
            errors
        )) {
            return "staff/profile/change-password";
        }
        flash.addFlashAttribute("successMessage", "Đã đổi mật khẩu thành công.");
        return "redirect:/staff/profile";
    }
}
