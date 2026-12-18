
package com.magnus.magnus.service;

import org.springframework.stereotype.Service;

import com.magnus.magnus.entity.GeneralSetting;
import com.magnus.magnus.repository.GeneralSettingRepository;

@Service
public class GeneralSettingService {

    private final GeneralSettingRepository repository;

    public GeneralSettingService(GeneralSettingRepository repository) {
        this.repository = repository;
    }

    // Get saved settings. If no settings exist, create default settings.
    public GeneralSetting getSettings() {

        return repository.findAll()
                .stream()
                .findFirst()
                .orElseGet(() -> {

                    GeneralSetting settings = new GeneralSetting();

                    settings.setAppName("Magnus");
                    settings.setLanguage("English");
                    settings.setDateFormat("DD-MM-YYYY");
                    settings.setTimeFormat("12-hour");
                    settings.setEmailNotifications(true);
                    settings.setEmployeeNotifications(true);
                    settings.setSystemNotifications(true);
                    settings.setCompactDisplay(false);

                    return repository.save(settings);
                });
    }

    // Save or update settings.
    public GeneralSetting saveSettings(GeneralSetting settings) {

        GeneralSetting existingSettings = repository.findAll()
                .stream()
                .findFirst()
                .orElse(null);

        if (existingSettings != null) {
            settings.setId(existingSettings.getId());
        }

        return repository.save(settings);
    }
}
