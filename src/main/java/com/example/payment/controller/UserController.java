package com.example.payment.controller;

import com.example.payment.dto.UserForm;
import com.example.payment.entity.Role;
import com.example.payment.entity.User;
import com.example.payment.service.BusinessException;
import com.example.payment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        UserForm form = new UserForm();
        form.setRole(Role.USER);
        form.setActive(true);
        model.addAttribute("form", form);
        model.addAttribute("roles", Role.values());
        model.addAttribute("editMode", false);
        return "users/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") UserForm form, BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasErrors()) {
            try {
                User user = userService.create(form);
                redirectAttributes.addFlashAttribute("successMessage",
                        "User " + user.getUsername() + " has been created.");
                return "redirect:/users";
            } catch (BusinessException e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        model.addAttribute("roles", Role.values());
        model.addAttribute("editMode", false);
        return "users/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("form", userService.toForm(userService.getById(id)));
        model.addAttribute("roles", Role.values());
        model.addAttribute("editMode", true);
        return "users/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("form") UserForm form,
                         BindingResult result, Principal principal, Model model,
                         RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                User user = userService.update(id, form, principal.getName());
                redirectAttributes.addFlashAttribute("successMessage",
                        "User " + user.getUsername() + " has been updated.");
                return "redirect:/users";
            } catch (BusinessException e) {
                model.addAttribute("errorMessage", e.getMessage());
            }
        }
        model.addAttribute("roles", Role.values());
        model.addAttribute("editMode", true);
        return "users/form";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.toggleActive(id, principal.getName());
            String state = user.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("successMessage",
                    "User " + user.getUsername() + " has been " + state + ".");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/users";
    }
}
