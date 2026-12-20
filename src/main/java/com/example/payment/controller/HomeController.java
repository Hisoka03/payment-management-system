package com.example.payment.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // after login, each role goes to its own start page
    @GetMapping("/")
    public String home(Authentication authentication) {
        boolean canSeeDashboard = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_PAYMENT_MANAGER"));
        return canSeeDashboard ? "redirect:/dashboard" : "redirect:/transactions";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/403";
    }
}
