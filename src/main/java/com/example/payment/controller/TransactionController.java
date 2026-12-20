package com.example.payment.controller;

import com.example.payment.dto.TransactionFilter;
import com.example.payment.dto.TransactionForm;
import com.example.payment.entity.PaymentTransaction;
import com.example.payment.entity.Role;
import com.example.payment.entity.TransactionStatus;
import com.example.payment.entity.User;
import com.example.payment.service.BusinessException;
import com.example.payment.service.SettingsService;
import com.example.payment.service.TransactionService;
import com.example.payment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;
    private final SettingsService settingsService;

    public TransactionController(TransactionService transactionService, UserService userService,
                                 SettingsService settingsService) {
        this.transactionService = transactionService;
        this.userService = userService;
        this.settingsService = settingsService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PAYMENT_MANAGER', 'USER')")
    public String list(@ModelAttribute("filter") TransactionFilter filter, Principal principal, Model model) {
        User currentUser = userService.getByUsername(principal.getName());
        Page<PaymentTransaction> page = transactionService.search(filter, currentUser);

        model.addAttribute("page", page);
        model.addAttribute("transactions", page.getContent());
        model.addAttribute("statuses", TransactionStatus.values());
        model.addAttribute("methods", settingsService.getAllPaymentMethods());
        model.addAttribute("filterQuery", filter.toQueryString());
        model.addAttribute("isManager", currentUser.getRole() == Role.PAYMENT_MANAGER);
        return "transactions/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('PAYMENT_MANAGER', 'USER')")
    public String newForm(Model model) {
        TransactionForm form = new TransactionForm();
        form.setTransactionDate(LocalDate.now());
        model.addAttribute("form", form);
        prepareForm(model, false, null);
        return "transactions/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('PAYMENT_MANAGER', 'USER')")
    public String create(@Valid @ModelAttribute("form") TransactionForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            prepareForm(model, false, null);
            return "transactions/form";
        }
        try {
            User currentUser = userService.getByUsername(principal.getName());
            PaymentTransaction saved = transactionService.create(form, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Transaction " + saved.getReference() + " has been registered with the status Pending.");
            return "redirect:/transactions/" + saved.getId();
        } catch (BusinessException e) {
            model.addAttribute("errorMessage", e.getMessage());
            prepareForm(model, false, null);
            return "transactions/form";
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PAYMENT_MANAGER', 'USER')")
    public String detail(@PathVariable("id") Long id, Principal principal, Model model) {
        User currentUser = userService.getByUsername(principal.getName());
        PaymentTransaction transaction = transactionService.getForUser(id, currentUser);
        boolean isManager = currentUser.getRole() == Role.PAYMENT_MANAGER;
        boolean pending = transaction.getStatus() == TransactionStatus.PENDING;

        model.addAttribute("transaction", transaction);
        model.addAttribute("history", transactionService.getHistory(id));
        model.addAttribute("isManager", isManager);
        model.addAttribute("canEdit", isManager && pending);
        model.addAttribute("newStatuses",
                List.of(TransactionStatus.SUCCESSFUL, TransactionStatus.FAILED, TransactionStatus.CANCELLED));
        model.addAttribute("backUrl", currentUser.getRole() == Role.ADMIN ? "/monitoring" : "/transactions");
        return "transactions/detail";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('PAYMENT_MANAGER')")
    public String editForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        PaymentTransaction transaction = transactionService.getById(id);
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only pending transactions can be modified.");
            return "redirect:/transactions/" + id;
        }
        model.addAttribute("form", transactionService.toForm(transaction));
        prepareForm(model, true, transaction);
        return "transactions/form";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('PAYMENT_MANAGER')")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") TransactionForm form,
                         BindingResult result, Principal principal, Model model,
                         RedirectAttributes redirectAttributes) {
        PaymentTransaction transaction = transactionService.getById(id);
        if (result.hasErrors()) {
            prepareForm(model, true, transaction);
            return "transactions/form";
        }
        try {
            transactionService.update(id, form, userService.getByUsername(principal.getName()));
            redirectAttributes.addFlashAttribute("successMessage", "The transaction has been updated.");
            return "redirect:/transactions/" + id;
        } catch (BusinessException e) {
            model.addAttribute("errorMessage", e.getMessage());
            prepareForm(model, true, transaction);
            return "transactions/form";
        }
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasRole('PAYMENT_MANAGER')")
    public String changeStatus(@PathVariable("id") Long id,
                               @RequestParam(value = "newStatus", required = false) TransactionStatus newStatus,
                               @RequestParam(value = "comment", required = false) String comment,
                               Principal principal, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.getByUsername(principal.getName());
            PaymentTransaction transaction = transactionService.changeStatus(id, newStatus, comment, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Status changed to " + transaction.getStatus().getLabel() + ".");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transactions/" + id;
    }

    private void prepareForm(Model model, boolean editMode, PaymentTransaction transaction) {
        model.addAttribute("methods", settingsService.getActivePaymentMethods());
        model.addAttribute("editMode", editMode);
        model.addAttribute("transaction", transaction);
    }
}
