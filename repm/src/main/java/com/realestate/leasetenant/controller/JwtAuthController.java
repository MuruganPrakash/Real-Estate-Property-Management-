package com.realestate.leasetenant.controller;

import com.realestate.leasetenant.config.JwtAuthenticationFilter;
import com.realestate.leasetenant.dto.JwtAuthRequest;
import com.realestate.leasetenant.dto.JwtAuthResponse;
import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;
import com.realestate.leasetenant.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class JwtAuthController {

    private final UserCredentialRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public JwtAuthController(UserCredentialRepository userRepo,
                             PasswordEncoder passwordEncoder,
                             JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // ✅ Thymeleaf login page
    @GetMapping("/login")
    public String loginPage() {
        return "usermodule/login";
    }

    // ✅ Thymeleaf form POST — sets JWT in cookie and redirects by role
    @PostMapping("/login")
    public String loginForm(@RequestParam String email,
                            @RequestParam String password,
                            @RequestParam(required = false) String portalRole,
                            HttpServletResponse response,
                            org.springframework.ui.Model model) {

        UserCredential user = userRepo.findByEmail(email.toLowerCase().trim()).orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Invalid email or password");
            return "usermodule/login";
        }

        if (!user.isActive()) {
            model.addAttribute("error", "Account is inactive");
            return "usermodule/login";
        }
        
// ✅ ADD HERE
if (portalRole != null && !portalRole.equals(user.getRole())) {
    model.addAttribute("error", "Invalid role selected");
    return "usermodule/login";
}

        if (user.isTemporaryPassword()) {
            // Set cookie first, then redirect to force-reset
            setCookie(response, user);
            return "redirect:/portal/force-reset";
        }

        // Generate JWT and set as cookie
        setCookie(response, user);

        // Redirect based on role
        return "redirect:" + getRedirectUrl(user.getRole());
    }

    // ✅ API login (for Postman / external clients) — returns JSON + sets cookie
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody JwtAuthRequest request, HttpServletResponse response) {
        UserCredential user = userRepo.findByEmail(request.getEmail().toLowerCase().trim())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        if (!user.isActive()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Account is inactive"));
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        // Also set cookie for browser use
        Cookie cookie = new Cookie(JwtAuthenticationFilter.JWT_COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(86400); // 1 day
        response.addCookie(cookie);

        return ResponseEntity.ok(new JwtAuthResponse(token, user.getRole(), user.getEmail()));
    }

    // ✅ Token validation (for API clients)
    @GetMapping("/api/auth/validate")
    @ResponseBody
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false, "error", "Missing or invalid token"));
        }
        try {
            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);
            boolean expired = jwtUtil.isTokenExpired(token);
            if (expired) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("valid", false, "error", "Token expired"));
            }
            return ResponseEntity.ok(Map.of("valid", true, "email", username, "role", role));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false, "error", "Invalid token"));
        }
    }

    // ✅ Logout — clears the JWT cookie
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie(JwtAuthenticationFilter.JWT_COOKIE_NAME, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Delete cookie
        response.addCookie(cookie);
        return "redirect:/login?logout";
    }

    // Helper: set JWT cookie
    private void setCookie(HttpServletResponse response, UserCredential user) {
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        Cookie cookie = new Cookie(JwtAuthenticationFilter.JWT_COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(600); // 10 mins (10*60)
        response.addCookie(cookie);
    }

    // Helper: get redirect URL based on role
    private String getRedirectUrl(String role) {
        return switch (role) {
            case "ROLE_ADMIN" -> "/admin/dashboard";
            case "ROLE_ACCOUNTANT" -> "/reports/dashboard";
            case "ROLE_PROPERTY_MANAGER" -> "/manager/dashboard";
            case "ROLE_LEASE_AGENT" -> "/agent/dashboard";
            case "ROLE_MAINTENANCE_TEAM" -> "/maintenance/dashboard";
            case "ROLE_TECHNICIAN" -> "/technician/dashboard";
            case "ROLE_TENANT" -> "/tenant/dashboard";
            default -> "/login";
        };
    }
}