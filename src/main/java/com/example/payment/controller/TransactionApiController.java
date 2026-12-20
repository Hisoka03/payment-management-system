package com.example.payment.controller;

import com.example.payment.dto.DashboardStats;
import com.example.payment.dto.StatsFilter;
import com.example.payment.dto.TransactionDto;
import com.example.payment.dto.TransactionFilter;
import com.example.payment.entity.Role;
import com.example.payment.entity.User;
import com.example.payment.service.StatisticsService;
import com.example.payment.service.TransactionService;
import com.example.payment.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small REST API (JSON). Same access rules as the web pages.
 * Example: curl -u manager:manager123 http://localhost:8081/api/transactions?status=PENDING
 */
@RestController
@RequestMapping("/api")
public class TransactionApiController {

    private final TransactionService transactionService;
    private final StatisticsService statisticsService;
    private final UserService userService;

    public TransactionApiController(TransactionService transactionService, StatisticsService statisticsService,
                                    UserService userService) {
        this.transactionService = transactionService;
        this.statisticsService = statisticsService;
        this.userService = userService;
    }

    @GetMapping("/transactions")
    public List<TransactionDto> list(@ModelAttribute TransactionFilter filter, Principal principal) {
        User currentUser = userService.getByUsername(principal.getName());
        Long ownerId = currentUser.getRole() == Role.USER ? currentUser.getId() : null;
        return transactionService.searchAll(filter, ownerId).stream()
                .map(TransactionDto::from)
                .toList();
    }

    @GetMapping("/transactions/{id}")
    public TransactionDto get(@PathVariable("id") Long id, Principal principal) {
        User currentUser = userService.getByUsername(principal.getName());
        return TransactionDto.from(transactionService.getForUser(id, currentUser));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'PAYMENT_MANAGER')")
    public Map<String, Object> stats(@ModelAttribute StatsFilter filter) {
        DashboardStats stats = statisticsService.compute(filter);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCount", stats.getTotalCount());
        result.put("totalAmount", stats.getTotalAmount());
        result.put("successfulAmount", stats.getSuccessfulAmount());
        result.put("successful", stats.getSuccessfulCount());
        result.put("failed", stats.getFailedCount());
        result.put("pending", stats.getPendingCount());
        result.put("cancelled", stats.getCancelledCount());
        return result;
    }
}
