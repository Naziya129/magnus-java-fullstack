
package com.magnus.magnus.controller;

import java.security.Principal;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Controller
public class ProfileSettingsController {

    private final UserService userService;

    public ProfileSettingsController(UserService userService) {
        this.userService = userService;
    }

    // Display Profile Settings
    @GetMapping("/settings/profile")
    public String showProfileSettings(Model model, Principal principal) {

        // Load the account that is actually logged in
        User user = principal == null ? null
                : userService.getUserByEmail(principal.getName()).orElse(null);

        if (user == null) {
            model.addAttribute("error",
                    "Your account could not be found. Please log in again.");
            return "profile-settings";
        }

        ProfileForm profile = new ProfileForm();

        profile.setId(user.getId());
        profile.setFullName(user.getFullName());
        profile.setEmail(user.getEmail());
        profile.setMobileNumber(user.getMobileNumber());

        model.addAttribute("profile", profile);

        return "profile-settings";
    }

    // Update Profile
    @PostMapping("/settings/profile/update")
    public String updateProfile(
            @Valid @ModelAttribute("profile") ProfileForm profile,
            BindingResult bindingResult,
            Model model,
            Principal principal,
            HttpServletRequest request) {

        if (bindingResult.hasErrors()) {
            return "profile-settings";
        }

        // Only the logged-in user may edit their own profile
        User user = principal == null ? null
                : userService.getUserByEmail(principal.getName()).orElse(null);

        if (user == null || !user.getId().equals(profile.getId())) {
            model.addAttribute("error", "User not found.");
            return "profile-settings";
        }

        // Check duplicate email excluding current user
        if (userService.isEmailAlreadyExists(profile.getEmail())
                && !user.getEmail().equalsIgnoreCase(
                        profile.getEmail().trim())) {

            bindingResult.rejectValue(
                    "email",
                    "duplicate.email",
                    "This email is already registered."
            );

            return "profile-settings";
        }

        boolean emailChanged =
                !user.getEmail().equalsIgnoreCase(profile.getEmail().trim());

        user.setFullName(profile.getFullName().trim());
        user.setEmail(profile.getEmail().trim());
        user.setMobileNumber(profile.getMobileNumber().trim());

        // Preserve existing password, role and status
        userService.saveUser(user);

        // The email is the login name, so sign in again with the new one
        if (emailChanged) {
            if (request.getSession(false) != null) {
                request.getSession(false).invalidate();
            }
            SecurityContextHolder.clearContext();
            return "redirect:/login?profileUpdated=true";
        }

        return "redirect:/settings/profile?success";
    }

    // Display Change Password Page
    @GetMapping("/settings/password")
    public String showChangePasswordPage(Model model, Principal principal) {
        model.addAttribute("accountEmail",
                principal == null ? "" : principal.getName());
        return "change-password";
    }

    // Update Password in Database
    @PostMapping("/settings/password/update")
    public String updatePassword(
            @RequestParam(required = false) String email,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        // Always change the password of the logged-in account
        email = principal == null ? null : principal.getName();

        // Check empty fields
        if (email == null || email.trim().isEmpty()
                || currentPassword == null || currentPassword.isEmpty()
                || newPassword == null || newPassword.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "All fields are required."
            );

            return "redirect:/settings/password";
        }

        // Check password length
        if (newPassword.length() < 8) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must contain at least 8 characters."
            );

            return "redirect:/settings/password";
        }

        // Check current and new password
        if (currentPassword.equals(newPassword)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must be different from current password."
            );

            return "redirect:/settings/password";
        }

        // Check confirmation
        if (!newPassword.equals(confirmPassword)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password and confirm password do not match."
            );

            return "redirect:/settings/password";
        }

        // Check whether account exists and update password
        boolean updated = userService.changePassword(
                email.trim(),
                currentPassword,
                newPassword
        );

        if (updated) {

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Password updated successfully!"
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Password update failed. Check your account email and current password."
            );
        }

        return "redirect:/settings/password";
    }

    // Profile Form DTO
    public static class ProfileForm {

        private Long id;

        @NotBlank(message = "Full Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        private String email;

        @NotBlank(message = "Mobile Number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit mobile number"
        )
        private String mobileNumber;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getMobileNumber() {
            return mobileNumber;
        }

        public void setMobileNumber(String mobileNumber) {
            this.mobileNumber = mobileNumber;
        }
    }
}
