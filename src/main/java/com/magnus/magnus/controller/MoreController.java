
package com.magnus.magnus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MoreController {

    // More Options main page
    @GetMapping("/more")
    public String showMoreOptions() {
        return "more";
    }

    // Multiple Tabs
    @GetMapping("/more/tabs")
    public String showMultipleTabs() {
        return "multiple-tabs";
    }

    // Menu with Sub Menus
    @GetMapping("/more/menu")
    public String showMenu() {
        return "menu";
    }

    // Autocomplete
    @GetMapping("/more/autocomplete")
    public String showAutocomplete() {
        return "autocomplete";
    }

    // Collapsible Content
    @GetMapping("/more/collapsible")
    public String showCollapsible() {
        return "collapsible";
    }

    // Images
    @GetMapping("/more/images")
    public String showImages() {
        return "images";
    }
    
 // Slider
    @GetMapping("/more/slider")
    public String showSlider() {
        return "slider";
    }
    
 // Tooltips
    @GetMapping("/more/tooltips")
    public String showTooltips() {
        return "tooltips";
    }
    
 // Popups
    @GetMapping("/more/popups")
    public String showPopups() {
        return "popups";
    }
    
    @GetMapping("/more/links")
    public String showLinks() {
        return "links";
    }
    
    @GetMapping("/more/css")
    public String showCssProperties() {
        return "css-properties";
    }
    
    @GetMapping("/more/iframes")
    public String showIframes() {
        return "iframes";
    }
}
