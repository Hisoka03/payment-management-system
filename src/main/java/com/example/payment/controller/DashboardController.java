package com.example.payment.controller;

import com.example.payment.dto.StatsFilter;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.service.StatisticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
@PreAuthorize("hasAnyRole('ADMIN', 'PAYMENT_MANAGER')")
public class DashboardController {

    private final StatisticsService statisticsService;

    public DashboardController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String dashboard(@ModelAttribute("filter") StatsFilter filter, Model model) {
        if (filter.getFromDate() != null && filter.getToDate() != null
                && filter.getFromDate().isAfter(filter.getToDate())) {
            model.addAttribute("errorMessage", "The start date must be before the end date.");
        }
        model.addAttribute("stats", statisticsService.compute(filter));
        model.addAttribute("statuses", TransactionStatus.values());
        return "dashboard";
    }
}
