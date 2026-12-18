package com.magnus.magnus.controller;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.service.UserService;

import jakarta.servlet.http.HttpSession;

/**
 * Forgot password flow (no e-mail server required):
 *
 *   1. /forgot-password  - user enters registered email + registered mobile
 *   2. details are verified against the database
 *   3. /reset-password   - user sets a new password (valid for 10 minutes)
 *   4. redirect to /login with a success message
 */
@Controller
public class ForgotPasswordController {

    private static final String SESSION_EMAIL = "PASSWORD_RESET_EMAIL";
    private static final String SESSION_EXPIRES = "PASSWORD_RESET_EXPIRES";

    private static final long RESET_WINDOW_MS = 10L * 60 * 1000;
    private static final long LOCK_MS = 15L * 60 * 1000;
    private static final int MAX_ATTEMPTS = 5;

    private static final String NO_MATCH_MESSAGE =
            "The email address and mobile number do not match our records.";

    private final UserService userService;

    // email -> {failed attempts, locked-until time}
    private final Map<String, long[]> attempts = new ConcurrentHashMap<>();

    public ForgotPasswordController(UserService userService) {
        this.userService = userService;
    }

    // Step 1 - open the page
    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    // Step 2 - verify email + mobile number
    @PostMapping("/forgot-password")
    public String verifyAccount(
            @RequestParam("email") String email,
            @RequestParam("mobileNumber") String mobileNumber,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        email = email == null ? "" : email.trim();
        String mobile = normalizeMobile(mobileNumber);

        if (email.isEmpty() || mobile.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please enter your registered email and mobile number.");
            return "redirect:/forgot-password";
        }

        String key = email.toLowerCase();

        if (isLocked(key)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Too many failed attempts. Please try again after 15 minutes.");
            return "redirect:/forgot-password";
        }

        Optional<User> optionalUser = userService.getUserByEmail(email);

        boolean verified = optionalUser.isPresent()
                && "active".equalsIgnoreCase(
                        String.valueOf(optionalUser.get().getStatus()).trim())
                && mobile.equals(optionalUser.get().getMobileNumber());

        if (!verified) {
            registerFailure(key);
            redirectAttributes.addFlashAttribute("errorMessage", NO_MATCH_MESSAGE);
            return "redirect:/forgot-password";
        }

        attempts.remove(key);

        session.setAttribute(SESSION_EMAIL, optionalUser.get().getEmail());
        session.setAttribute(SESSION_EXPIRES,
                System.currentTimeMillis() + RESET_WINDOW_MS);

        return "redirect:/reset-password";
    }

    // Step 3 - show "set new password" page
    @GetMapping("/reset-password")
    public String showResetPasswordPage(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        String email = verifiedEmail(session);

        if (email == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please verify your account first. Your reset session may have expired.");
            return "redirect:/forgot-password";
        }

        model.addAttribute("resetEmail", email);
        return "reset-password";
    }

    // Step 4 - save the new password
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String email = verifiedEmail(session);

        if (email == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Your reset session has expired. Please verify your account again.");
            return "redirect:/forgot-password";
        }

        if (newPassword == null || newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "New password must contain at least 8 characters.");
            return "redirect:/reset-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "New password and confirm password do not match.");
            return "redirect:/reset-password";
        }

        boolean updated = userService.adminResetPassword(email, newPassword);

        session.removeAttribute(SESSION_EMAIL);
        session.removeAttribute(SESSION_EXPIRES);

        if (!updated) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Password could not be updated. Please try again.");
            return "redirect:/forgot-password";
        }

        return "redirect:/login?reset=true";
    }

    // ---------- helpers ----------

    // Returns the verified email if the reset session is still valid
    private String verifiedEmail(HttpSession session) {

        Object email = session.getAttribute(SESSION_EMAIL);
        Object expires = session.getAttribute(SESSION_EXPIRES);

        if (email == null || !(expires instanceof Long)
                || System.currentTimeMillis() > (Long) expires) {

            session.removeAttribute(SESSION_EMAIL);
            session.removeAttribute(SESSION_EXPIRES);
            return null;
        }

        return email.toString();
    }

    // Keep digits only; accept +91 / 91 / 0 prefixes
    private String normalizeMobile(String mobile) {

        if (mobile == null) {
            return "";
        }

        String digits = mobile.replaceAll("\\D", "");

        if (digits.length() == 12 && digits.startsWith("91")) {
            digits = digits.substring(2);
        } else if (digits.length() == 11 && digits.startsWith("0")) {
            digits = digits.substring(1);
        }

        return digits;
    }

    private boolean isLocked(String key) {
        long[] state = attempts.get(key);
        return state != null && state[1] > System.currentTimeMillis();
    }

    private void registerFailure(String key) {

        attempts.compute(key, (k, state) -> {

            long now = System.currentTimeMillis();

            // start fresh if there is no record or an old lock has expired
            if (state == null || (state[1] != 0 && state[1] <= now)) {
                state = new long[] {0, 0};
            }

            state[0]++;

            if (state[0] >= MAX_ATTEMPTS) {
                state[0] = 0;
                state[1] = now + LOCK_MS;
            }

            return state;
        });
    }
}
