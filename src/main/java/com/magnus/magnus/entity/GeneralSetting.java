
package com.magnus.magnus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "general_settings")
public class GeneralSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String appName;

    private String language;

    private String dateFormat;

    private String timeFormat;

    private boolean emailNotifications;

    private boolean employeeNotifications;

    private boolean systemNotifications;

    private boolean compactDisplay;

    public GeneralSetting() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public String getTimeFormat() {
        return timeFormat;
    }

    public void setTimeFormat(String timeFormat) {
        this.timeFormat = timeFormat;
    }

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public boolean isEmployeeNotifications() {
        return employeeNotifications;
    }

    public void setEmployeeNotifications(boolean employeeNotifications) {
        this.employeeNotifications = employeeNotifications;
    }

    public boolean isSystemNotifications() {
        return systemNotifications;
    }

    public void setSystemNotifications(boolean systemNotifications) {
        this.systemNotifications = systemNotifications;
    }

    public boolean isCompactDisplay() {
        return compactDisplay;
    }

    public void setCompactDisplay(boolean compactDisplay) {
        this.compactDisplay = compactDisplay;
    }
}
