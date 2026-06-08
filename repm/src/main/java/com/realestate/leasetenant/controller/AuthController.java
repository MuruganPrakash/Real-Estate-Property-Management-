package com.realestate.leasetenant.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    // ❌ COMMENTED OUT — Login is now handled by JwtAuthController with JWT cookie
    // @GetMapping("/login")
    // public String login() {
    //     return "login";
    // }

    @GetMapping("/redirect")
    public String redirect(Authentication auth) {

        if (auth == null || !auth.isAuthenticated()) {
            System.out.println("❌ Authentication object is null or unauthenticated.");
            return "redirect:/login";
        }

        System.out.println("👤 Logged in User: " + auth.getName());
        System.out.println("🎖️ Assigned Authorities: " + auth.getAuthorities());

        boolean isAgent = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT") || a.getAuthority().equals("AGENT"));
                
        boolean isTenant = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TENANT") || a.getAuthority().equals("TENANT"));

        if (isAgent) {
            System.out.println("➡️ Redirecting to Agent Dashboard...");
            return "redirect:/agent/dashboard";
        }

        if (isTenant) {
            System.out.println("➡️ Redirecting to Tenant Dashboard...");
            return "redirect:/tenant/dashboard";
        }

        System.out.println("⚠️ No matching roles found! Falling back to login.");
        return "redirect:/login?error=noforwardrole";
    }
}