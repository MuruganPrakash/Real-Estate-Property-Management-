

package com.realestate.leasetenant.config;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserCredentialRepository userRepo;

    public CustomAuthenticationSuccessHandler(UserCredentialRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
        String email = authentication.getName().toLowerCase().trim();
        String selectedFormRole = request.getParameter("portalRole");

        System.out.println("=== INTEGRATED MULTI-PORTAL LOGIN TRACE ===");
        System.out.println("User Identity Session: " + email);
        System.out.println("Assigned Security Roles: " + roles);
        System.out.println("Form Selector Parameter: " + selectedFormRole);

        UserCredential user = userRepo.findByEmail(email).orElse(null);

        // Safely redirect temporary credentials to our non-restricted pipeline endpoint
        if (user != null && user.isTemporaryPassword()) {
            response.sendRedirect("/portal/force-reset");
            return;
        }

        if ("ADMIN".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_ADMIN")) {
            response.sendRedirect("/admin/dashboard");
            return;
        }
        // Added Accountant Role Form Parameter Matching Branch
        if ("ACCOUNTANT".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_ACCOUNTANT")) {
            response.sendRedirect("/reports/dashboard");
            return;
        }

        if ("PROPERTY_MANAGER".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_PROPERTY_MANAGER")) {
            response.sendRedirect("/manager/dashboard");
            return;
        }

        if ("LEASE_AGENT".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_LEASE_AGENT")) {
            response.sendRedirect("/agent/dashboard");
            return;
        }

        if ("MAINTENANCE_TEAM".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_MAINTENANCE_TEAM")) {
            response.sendRedirect("/maintenance/dashboard");
            return;
        }

        if ("TECHNICIAN".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_TECHNICIAN")) {
            response.sendRedirect("/technician/dashboard");
            return;
        }

        if ("TENANT".equalsIgnoreCase(selectedFormRole) && roles.contains("ROLE_TENANT")) {
            response.sendRedirect("/tenant/dashboard");
            return;
        }

        // If a portalRole was selected but didn't match the user's actual role, show role mismatch error
        if (selectedFormRole != null && !selectedFormRole.isEmpty()) {
            System.out.println("⚠️ Role mismatch! Selected: " + selectedFormRole + ", Actual roles: " + roles);
            request.getSession().invalidate();
            response.sendRedirect("/login?error=role_mismatch");
            return;
        }

        // Automatic Fallback Matching (only when no portalRole was selected)
        if (roles.contains("ROLE_ADMIN")) {
            response.sendRedirect("/admin/dashboard");
        } else if (roles.contains("ROLE_ACCOUNTANT")) {
            response.sendRedirect("/reports/dashboard");
        } else if (roles.contains("ROLE_PROPERTY_MANAGER")) {
            response.sendRedirect("/manager/dashboard");
        } else if (roles.contains("ROLE_LEASE_AGENT")) {
            response.sendRedirect("/agent/dashboard");
        } else if (roles.contains("ROLE_MAINTENANCE_TEAM")) {
            response.sendRedirect("/maintenance/dashboard");
        } else if (roles.contains("ROLE_TECHNICIAN")) {
            response.sendRedirect("/technician/dashboard");
        } else if (roles.contains("ROLE_TENANT")) {
            response.sendRedirect("/tenant/dashboard");
        } else {
            response.sendRedirect("/login?error=true");
        }
    }
}