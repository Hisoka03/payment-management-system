package com.example.payment.controller;

import com.example.payment.service.TransactionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Follow-up of the statuses: pending and failed transactions, last status changes.
 * The administrator can only read this page.
 */
@Controller
@RequestMapping("/monitoring")
@PreAuthorize("hasAnyRole('ADMIN', 'PAYMENT_MANAGER')")
public class MonitoringController {

    private final TransactionService transactionService;

    public MonitoringController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public String monitoring(Model model) {
        model.addAttribute("counts", transactionService.countByStatus());
        model.addAttribute("pendingList", transactionService.pendingOldestFirst());
        model.addAttribute("failedList", transactionService.failedLatestFirst());
        model.addAttribute("latestChanges", transactionService.latestStatusChanges());
        return "monitoring";
    }
}
