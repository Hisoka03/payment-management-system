package com.example.payment.controller;

import com.example.payment.entity.Role;
import com.example.payment.service.SettingsService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Values needed by every page (currency and role shown in the navigation bar).
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final SettingsService settingsService;

    public GlobalModelAttributes(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @ModelAttribute("currency")
    public String currency() {
        return settingsService.getCurrency();
    }

    @ModelAttribute("userInitial")
    public String userInitial() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isEmpty()) {
            return "";
        }
        return authentication.getName().substring(0, 1).toUpperCase();
    }

    @ModelAttribute("roleLabel")
    public String roleLabel() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return "";
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name.startsWith("ROLE_")) {
                try {
                    return Role.valueOf(name.substring(5)).getLabel();
                } catch (IllegalArgumentException e) {
                    // not one of our roles
                }
            }
        }
        return "";
    }
}
