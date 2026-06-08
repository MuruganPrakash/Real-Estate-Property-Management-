package com.realestate.leasetenant.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.*;
import com.realestate.leasetenant.repository.*;
import com.realestate.leasetenant.service.EmailService;

@Controller
@RequestMapping("/admin")
public class AdminPortalController {

    private final PropertyRepository propertyRepo;
    private final UnitRepository unitRepo;
    private final LeaseRepository leaseRepo;
    private final PaymentRepository paymentRepo;
    private final TenantRepository tenantRepo;
    private final WorkOrderRepository workOrderRepo;
    private final UserCredentialRepository userRepo;
    private final PasswordEncoder encoder;
    private final EmailService emailService;

    public AdminPortalController(PropertyRepository propertyRepo, UnitRepository unitRepo,
                                 LeaseRepository leaseRepo, PaymentRepository paymentRepo,
                                 TenantRepository tenantRepo, WorkOrderRepository workOrderRepo,
                                 UserCredentialRepository userRepo, PasswordEncoder encoder, 
                                 EmailService emailService) {
        this.propertyRepo = propertyRepo;
        this.unitRepo = unitRepo;
        this.leaseRepo = leaseRepo;
        this.paymentRepo = paymentRepo;
        this.tenantRepo = tenantRepo;
        this.workOrderRepo = workOrderRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.emailService = emailService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        try {
            // --- 📊 AGGREGATE CORE COUNTS (With Repository Null Protection) ---
            long totalProperties = propertyRepo != null ? propertyRepo.count() : 0;
            long totalUnits = unitRepo != null ? unitRepo.count() : 0;
            long totalTenants = tenantRepo != null ? tenantRepo.count() : 0;

            // --- 📜 LEASE STATS (With Null and Stream Item Isolation) ---
            List<Lease> allLeases = leaseRepo != null ? leaseRepo.findAll() : new ArrayList<>();
            long activeLeases = allLeases.stream()
                    .filter(l -> l != null && l.getLeaseStatus() != null)
                    .filter(l -> "ACTIVE".equalsIgnoreCase(l.getLeaseStatus().toString().trim()))
                    .count();
            
            long terminatedLeases = allLeases.stream()
                    .filter(l -> l != null && l.getLeaseStatus() != null)
                    .filter(l -> "TERMINATED".equalsIgnoreCase(l.getLeaseStatus().toString().trim()))
                    .count();

            // --- 🛠️ MAINTENANCE WORK ORDERS (TOTAL vs RESOLVED) ---
            List<WorkOrder> allTickets = workOrderRepo != null ? workOrderRepo.findAll() : new ArrayList<>();
            long totalComplaints = allTickets.size();
            long resolvedComplaints = allTickets.stream()
                    .filter(t -> t != null && t.getStatus() != null)
                    .filter(t -> "RESOLVED".equalsIgnoreCase(t.getStatus().toString().trim()))
                    .count();
            
            // --- 💳 PAYMENT RECORD TRANSACTION AGGREGATIONS ---
            List<Payment> paymentHistory = paymentRepo != null ? paymentRepo.findAll() : new ArrayList<>();
            BigDecimal revenueCollected = paymentHistory.stream()
                    .filter(p -> p != null && p.getAmount() != null)
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // --- 👥 USER INDEX FILTERING ---
            List<UserCredential> allCredentials = userRepo != null ? userRepo.findAll() : new ArrayList<>();
            List<UserCredential> techniciansList = allCredentials.stream()
                    .filter(u -> u != null && u.getRole() != null && 
                            (u.getRole().toUpperCase().contains("TECHNICIAN") || u.getRole().toUpperCase().contains("MAINTENANCE")))
                    .collect(Collectors.toList());

            // --- 📑 BIND REAL-TIME ATTRIBUTES INTO THE MODEL ---
            model.addAttribute("totalProperties", totalProperties);
            model.addAttribute("totalUnits", totalUnits);
            model.addAttribute("totalTenants", totalTenants);
            
            model.addAttribute("activeLeases", activeLeases);
            model.addAttribute("terminatedLeases", terminatedLeases);
            
            model.addAttribute("totalComplaints", totalComplaints);
            model.addAttribute("resolvedComplaints", resolvedComplaints);
            model.addAttribute("totalRevenue", revenueCollected);

            // Fetch list mappings safely—falling back to empty lists to prevent Thymeleaf template engine crashes
            model.addAttribute("propertiesList", propertyRepo != null ? propertyRepo.findAll() : Collections.emptyList());
            model.addAttribute("unitsList", unitRepo != null ? unitRepo.findAll() : Collections.emptyList());
            model.addAttribute("leasesList", allLeases);
            model.addAttribute("paymentsList", paymentHistory);
            model.addAttribute("tenantsList", tenantRepo != null ? tenantRepo.findAll() : Collections.emptyList());
            model.addAttribute("techniciansList", techniciansList);
            model.addAttribute("staffRegistryList", allCredentials);

        } catch (Exception e) {
            // Logs the error directly to your console log terminal without stalling the server app thread
            System.err.println("❌ ERROR DURING ADMIN DASHBOARD DATA CONFLATION: " + e.getMessage());
            e.printStackTrace();

            // Safe Fallback defaults for the UI variables so the template can still load empty instead of throwing a 500
            model.addAttribute("totalProperties", 0);
            model.addAttribute("totalUnits", 0);
            model.addAttribute("totalTenants", 0);
            model.addAttribute("activeLeases", 0);
            model.addAttribute("terminatedLeases", 0);
            model.addAttribute("totalComplaints", 0);
            model.addAttribute("resolvedComplaints", 0);
            model.addAttribute("totalRevenue", BigDecimal.ZERO);
            
            model.addAttribute("propertiesList", Collections.emptyList());
            model.addAttribute("unitsList", Collections.emptyList());
            model.addAttribute("leasesList", Collections.emptyList());
            model.addAttribute("paymentsList", Collections.emptyList());
            model.addAttribute("tenantsList", Collections.emptyList());
            model.addAttribute("techniciansList", Collections.emptyList());
            model.addAttribute("staffRegistryList", Collections.emptyList());
        }

        return "admin_dashboard";
    }

    @PostMapping("/users/create")
    public String generateRoleProfile(@RequestParam("email") String email,
                                      @RequestParam("rawPassword") String rawPassword,
                                      @RequestParam("role") String role,
                                      RedirectAttributes ra) {
        String cleanEmail = email.toLowerCase().trim();
        
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            ra.addFlashAttribute("error", "Profile creation rejected: Email already exists.");
            return "redirect:/admin/dashboard";
        }

        UserCredential newStaff = new UserCredential();
        newStaff.setEmail(cleanEmail);
        newStaff.setPassword(encoder.encode(rawPassword));
        newStaff.setRole("ROLE_" + role.trim().toUpperCase());
        newStaff.setActive(true);
        newStaff.setTemporaryPassword(false);

        userRepo.save(newStaff);
        
        // Trigger background asynchronous email delivery thread
        emailService.sendStaffCredentials(cleanEmail, rawPassword, "ROLE_" + role.toUpperCase());
        
        ra.addFlashAttribute("success", "Account provisioned successfully for: " + role);
        return "redirect:/admin/dashboard";
    }
}