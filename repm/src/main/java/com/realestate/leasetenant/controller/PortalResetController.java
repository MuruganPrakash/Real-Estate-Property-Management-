package com.realestate.leasetenant.controller;


import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;

@Controller
@RequestMapping("/portal")
public class PortalResetController {

    private final UserCredentialRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public PortalResetController(UserCredentialRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ Serves the universal password modification screen to any user role
    @GetMapping("/force-reset")
    public String showForceResetPage(Authentication auth) {
        if (auth == null) return "redirect:/login";
        return "user/tenant_password_reset"; 
    }

    // ✅ Evaluates new password keys and dispatches roles cleanly to correct dashboards
    @PostMapping("/force-reset")
    public String handlePasswordReset(@RequestParam("newPassword") String newPassword,
                                      Authentication auth,
                                      RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";

        // Password validation: 8-20 chars, 1 uppercase, 1 number, 1 special character
        if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 20
                || !newPassword.matches(".*[A-Z].*")
                || !newPassword.matches(".*[0-9].*")
                || !newPassword.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            ra.addFlashAttribute("error", "Password must be 8-20 characters with at least one uppercase letter, one number, and one special character.");
            return "redirect:/portal/force-reset";
        }

        String email = auth.getName().toLowerCase().trim();
        UserCredential user = userRepo.findByEmail(email).orElse(null);

        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setTemporaryPassword(false);
            userRepo.save(user);

            ra.addFlashAttribute("success", "Security profile initialization complete! Account unlocked 🛡️");

            String role = user.getRole().trim().toUpperCase();
            if ("ROLE_PROPERTY_MANAGER".equals(role)) {
                return "redirect:/manager/dashboard";
            } else if ("ROLE_LEASE_AGENT".equals(role)) {
                return "redirect:/agent/dashboard";
            } else if ("ROLE_MAINTENANCE_TEAM".equals(role)) {
                return "redirect:/maintenance/dashboard";
            } else if ("ROLE_TECHNICIAN".equals(role)) {
                return "redirect:/technician/dashboard"; 
            } else if ("ROLE_TENANT".equals(role)) {
                return "redirect:/tenant/dashboard";
            }
        }
        return "redirect:/login";
    }
}