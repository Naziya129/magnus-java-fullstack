
package com.magnus.magnus.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.service.UserService;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Display user management page
    @GetMapping("/settings/users")
    public String showUsers(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("keyword", "");
        return "user-management";
    }

    // Save new user or update existing user
    @PostMapping("/settings/users/save")
    public String saveUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            Model model) {

        // Password: required for a new user, optional (keep old) on edit
        String rawPassword = user.getPassword();
        boolean blankPassword =
                rawPassword == null || rawPassword.trim().isEmpty();

        if (user.getId() == null && blankPassword) {
            bindingResult.rejectValue("password", "password.required",
                    "Password is required");
        } else if (!blankPassword && rawPassword.length() < 8) {
            bindingResult.rejectValue("password", "password.short",
                    "Password must contain at least 8 characters");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("keyword", "");
            return "user-management";
        }

        User existingUser = null;

        if (user.getId() != null) {
            existingUser = userService.getUserById(user.getId());
        }

        boolean emailChanged = existingUser == null ||
                !existingUser.getEmail().equalsIgnoreCase(user.getEmail());

        if (emailChanged &&
                userService.isEmailAlreadyExists(user.getEmail())) {

            bindingResult.rejectValue(
                    "email",
                    "duplicate.email",
                    "This email is already registered."
            );
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userService.getAllUsers());
            model.addAttribute("keyword", "");
            return "user-management";
        }

        userService.saveUser(user);
        return "redirect:/settings/users";
    }

    // Edit user
    @GetMapping("/settings/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {

        User user = userService.getUserById(id);

        if (user == null) {
            return "redirect:/settings/users";
        }

        model.addAttribute("user", user);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("keyword", "");

        return "user-management";
    }

    // Search users by name or email
    @GetMapping("/settings/users/search")
    public String searchUsers(
            @RequestParam(required = false) String keyword,
            Model model) {

        List<User> users;

        if (keyword == null || keyword.trim().isEmpty()) {
            users = userService.getAllUsers();
        } else {
            users = userService.searchUsers(keyword.trim());
        }

        model.addAttribute("user", new User());
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);

        return "user-management";
    }

    // Delete user
    @GetMapping("/settings/users/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {

        User target = userService.getUserById(id);

        // Never let someone delete the account they are logged in with
        if (target != null && principal != null
                && target.getEmail().equalsIgnoreCase(principal.getName())) {

            redirectAttributes.addFlashAttribute("message",
                    "You cannot delete the account you are currently logged in with.");
            return "redirect:/settings/users";
        }

        userService.deleteUser(id);
        return "redirect:/settings/users";
    }
}

