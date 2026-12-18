
package com.magnus.magnus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.magnus.magnus.entity.GeneralSetting;
import com.magnus.magnus.service.GeneralSettingService;

@Controller
public class GeneralSettingsController {

    private final GeneralSettingService generalSettingService;

    public GeneralSettingsController(GeneralSettingService generalSettingService) {
        this.generalSettingService = generalSettingService;
    }

    @GetMapping("/settings/general")
    public String showGeneralSettings(Model model) {

        GeneralSetting settings = generalSettingService.getSettings();

        model.addAttribute("settings", settings);

        return "general-settings";
    }

    @PostMapping("/settings/general/save")
    public String saveGeneralSettings(
            @ModelAttribute("settings") GeneralSetting settings,
            RedirectAttributes redirectAttributes) {

        generalSettingService.saveSettings(settings);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "General settings saved successfully!"
        );

        return "redirect:/settings/general";
    }
}
