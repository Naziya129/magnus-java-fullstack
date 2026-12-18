
package com.magnus.magnus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.service.UserService;

@Controller
public class AdminPasswordResetController {

    private final UserService userService;

    public AdminPasswordResetController(UserService userService) {
        this.userService = userService;
    }

    // Open admin password reset page
    @GetMapping("/admin/password-reset")
    public String showResetPage() {
        return "admin-password-reset";
    }

    // Search user by registered email
    @PostMapping("/admin/password-reset/search")
    public String searchUser(
            @RequestParam String email,
            Model model) {

        User user = userService.getUserByEmail(email).orElse(null);

        if (user == null) {
            model.addAttribute("errorMessage",
                    "No user found with this email address.");
        } else {
            model.addAttribute("user", user);
        }

        return "admin-password-reset";
    }

    // Reset user's password
    @PostMapping("/admin/password-reset/save")
    public String resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Passwords do not match.");
            return "redirect:/admin/password-reset";
        }

        boolean success =
                userService.adminResetPassword(email, newPassword);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "User password reset successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Password reset failed. Check the email and password length.");
        }

        return "redirect:/admin/password-reset";
    }
}

