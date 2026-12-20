package com.example.payment.controller;

import com.example.payment.entity.PaymentMethod;
import com.example.payment.service.BusinessException;
import com.example.payment.service.SettingsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Application configuration: currency and list of payment methods.
 */
@Controller
@RequestMapping("/settings")
@PreAuthorize("hasRole('ADMIN')")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public String settings(Model model) {
        model.addAttribute("methods", settingsService.getAllPaymentMethods());
        return "settings";
    }

    @PostMapping("/currency")
    public String updateCurrency(@RequestParam("currency") String currency, RedirectAttributes redirectAttributes) {
        try {
            settingsService.updateCurrency(currency);
            redirectAttributes.addFlashAttribute("successMessage",
                    "The currency has been changed. It is used for the new transactions.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/settings";
    }

    @PostMapping("/methods")
    public String addMethod(@RequestParam("name") String name, RedirectAttributes redirectAttributes) {
        try {
            settingsService.addPaymentMethod(name);
            redirectAttributes.addFlashAttribute("successMessage", "Payment method added.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/settings";
    }

    @PostMapping("/methods/{id}/toggle")
    public String toggleMethod(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            PaymentMethod method = settingsService.togglePaymentMethod(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    method.getName() + (method.isActive() ? " is now active." : " is now disabled."));
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/settings";
    }
}
