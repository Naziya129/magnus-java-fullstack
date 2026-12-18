package com.magnus.magnus.config;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.magnus.magnus.service.UserService;

/**
 * Makes the logged-in user's name available to every page as
 * ${currentUserName}, so headers show the real user instead of a
 * hard-coded "Administrator".
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;

    public GlobalModelAttributes(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(Principal principal) {

        if (principal == null) {
            return "Guest";
        }

        return userService.getUserByEmail(principal.getName())
                .map(u -> u.getFullName() != null
                        && !u.getFullName().isBlank()
                        ? u.getFullName()
                        : principal.getName())
                .orElse(principal.getName());
    }
}
