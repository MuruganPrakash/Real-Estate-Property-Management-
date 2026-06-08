//package com.realestate.leasetenant.controller;
//
//import java.security.Principal;
//import java.util.Collections;
//import java.util.List;
//
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//import com.realestate.leasetenant.model.Tenant;
//import com.realestate.leasetenant.model.Lease;
//import com.realestate.leasetenant.model.Unit;
//import com.realestate.leasetenant.model.Property;
//import com.realestate.leasetenant.model.UserCredential;
//import com.realestate.leasetenant.model.WorkOrder;
//import com.realestate.leasetenant.repository.TenantRepository;
//import com.realestate.leasetenant.repository.UserCredentialRepository;
//import com.realestate.leasetenant.repository.UnitRepository;
//import com.realestate.leasetenant.repository.WorkOrderRepository;
//import com.realestate.leasetenant.service.LeaseService;
//
//@Controller
//@RequestMapping("/tenant")
//public class TenantPortalController {
//
//    private final TenantRepository tenantRepo;
//    private final UserCredentialRepository userRepo;
//    private final LeaseService leaseService;
//    private final UnitRepository unitRepo;
//    private final WorkOrderRepository workOrderRepository;
//
//    public TenantPortalController(TenantRepository tenantRepo,
//                                  UserCredentialRepository userRepo,
//                                  LeaseService leaseService,
//                                  UnitRepository unitRepo,
//                                  WorkOrderRepository workOrderRepository) {
//        this.tenantRepo = tenantRepo;
//        this.userRepo = userRepo;
//        this.leaseService = leaseService;
//        this.unitRepo = unitRepo;
//        this.workOrderRepository = workOrderRepository;
//    }
//
//    @GetMapping("/dashboard")
//    public String dashboard(Authentication auth, Model model) {
//        if (auth == null) return "redirect:/login";
//
//        String email = auth.getName().toLowerCase().trim();
//        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
//        if (tenantId == null) return "redirect:/login?error=true";
//
//        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
//        if (tenant == null) return "redirect:/login?error=true";
//        model.addAttribute("tenant", tenant);
//
//        model.addAttribute("lease", null);
//        model.addAttribute("unit", null);
//        model.addAttribute("propertyName", "Greenwood Residential Complex");
//        model.addAttribute("propertyAddress", "742 Evergreen Terrace, Coimbatore");
//        
//        // ✅ FETCH REAL HISTORICAL COMPLAINTS FOR THIS TENANT
//        List<WorkOrder> tenantComplaints = workOrderRepository.findAll().stream()
//                .filter(w -> w.getTenantId() != null && w.getTenantId().longValue() == tenantId.longValue())
//                .toList();
//        model.addAttribute("complaints", tenantComplaints);
//
//        List<Lease> allLeases = leaseService.getAllLeases();
//        Lease activeLease = allLeases.stream()
//                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
//                .findFirst()
//                .orElse(null);
//
//        if (activeLease != null) {
//            model.addAttribute("lease", activeLease);
//            if (activeLease.getUnitId() != null) {
//                Unit unitObj = unitRepo.findByIdWithProperty(activeLease.getUnitId()).orElse(null);
//                if (unitObj != null) {
//                    model.addAttribute("unit", unitObj);
//                    if (unitObj.getProperty() != null) {
//                        model.addAttribute("propertyName", unitObj.getProperty().getName());
//                        model.addAttribute("propertyAddress", unitObj.getProperty().getAddress() + ", " + unitObj.getProperty().getCity());
//                    }
//                }
//            }
//        }
//        return "tenant_dashboard";
//    }
//
//    @GetMapping("/profile")
//    public String profile(Authentication auth, Model model) {
//        if (auth == null) return "redirect:/login";
//
//        String email = auth.getName().toLowerCase().trim();
//        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
//        if (tenantId == null) return "redirect:/login?error=true";
//
//        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
//        if (tenant == null) return "redirect:/login?error=true";
//        model.addAttribute("tenant", tenant);
//
//        model.addAttribute("lease", null);
//        model.addAttribute("unit", null);
//        model.addAttribute("propertyName", "Greenwood Heights Residency Hub");
//        model.addAttribute("propertyAddress", "742 Evergreen Terrace, Coimbatore");
//
//        List<Lease> allLeases = leaseService.getAllLeases();
//        Lease activeLease = allLeases.stream()
//                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
//                .findFirst()
//                .orElse(null);
//
//        if (activeLease != null) {
//            model.addAttribute("lease", activeLease);
//            if (activeLease.getUnitId() != null) {
//                Unit unitObj = unitRepo.findByIdWithProperty(activeLease.getUnitId()).orElse(null);
//                if (unitObj != null) {
//                    model.addAttribute("unit", unitObj);
//                    if (unitObj.getProperty() != null) {
//                        model.addAttribute("propertyName", unitObj.getProperty().getName());
//                        model.addAttribute("propertyAddress", unitObj.getProperty().getAddress() + ", " + unitObj.getProperty().getCity());
//                    }
//                }
//            }
//        }
//        return "tenant_profile";
//    }
//
//    @GetMapping("/checkout")
//    public String checkout(Authentication auth, Model model) {
//        if (auth == null) return "redirect:/login";
//
//        String email = auth.getName().toLowerCase().trim();
//        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
//        if (tenantId == null) return "redirect:/login?error=true";
//
//        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
//        if (tenant == null) return "redirect:/login?error=true";
//        model.addAttribute("tenant", tenant);
//
//        List<Lease> allLeases = leaseService.getAllLeases();
//        Lease activeLease = allLeases.stream()
//                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
//                .findFirst()
//                .orElse(null);
//
//        if (activeLease == null) {
//            return "redirect:/tenant/dashboard"; 
//        }
//
//        model.addAttribute("lease", activeLease);
//        return "tenant_checkout"; 
//    }
//
//    // ✅ CLEAN COMPLAINT REGISTRATION (Leaves Priority NULL for Maintenance Triage)
//    @PostMapping("/complaints/register")
//    public String registerComplaint(@RequestParam("unitId") Long unitId,
//                                    @RequestParam("tenantId") Long tenantId,
//                                    @RequestParam("description") String description,
//                                    Authentication auth,
//                                    RedirectAttributes ra) {
//        if (auth == null) return "redirect:/login";
//
//        WorkOrder workOrder = new WorkOrder();
//        workOrder.setUnitId(unitId);
//        workOrder.setTenantId(tenantId);
//        workOrder.setDescription(description);
//        workOrder.setStatus(WorkOrder.Status.OPEN);
//        workOrder.setReportedOn(java.time.LocalDateTime.now());
//        
//        // 🚨 priority is intentionally left NULL here.
//        // This prompts the Maintenance Team to set it manually from their panel.
//        workOrder.setPriority(null); 
//
//        try {
//            workOrderRepository.save(workOrder);
//            ra.addFlashAttribute("success", "Support ticket filed! Pending Central Maintenance Team structural evaluation review 🛠️");
//        } catch (Exception ex) {
//            ra.addFlashAttribute("error", "Failed to file ticket: " + ex.getMessage());
//        }
//        return "redirect:/tenant/dashboard";
//    }
//}


package com.realestate.leasetenant.controller;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.model.LeaseRequest;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.model.WorkOrder;
import com.realestate.leasetenant.model.Invoice;
import com.realestate.leasetenant.model.TenantRequest;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.TenantRequestRepository;
import com.realestate.leasetenant.repository.UserCredentialRepository;
import com.realestate.leasetenant.repository.UnitRepository;
import com.realestate.leasetenant.repository.WorkOrderRepository;
import com.realestate.leasetenant.repository.LeaseRequestRepository;
import com.realestate.leasetenant.service.LeaseService;
import com.realestate.leasetenant.service.BillingService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
@RequestMapping("/tenant")
public class TenantPortalController {

    private final TenantRepository tenantRepo;
    private final UserCredentialRepository userRepo;
    private final LeaseService leaseService;
    private final UnitRepository unitRepo;
    private final WorkOrderRepository workOrderRepository;
    private final BillingService billingService;
    private final PasswordEncoder passwordEncoder;
    private final TenantRequestRepository tenantRequestRepo;
    private final LeaseRequestRepository leaseRequestRepo;

    public TenantPortalController(TenantRepository tenantRepo,
                                  UserCredentialRepository userRepo,
                                  LeaseService leaseService,
                                  UnitRepository unitRepo,
                                  WorkOrderRepository workOrderRepository,
                                  BillingService billingService,
                                  PasswordEncoder passwordEncoder,
                                  TenantRequestRepository tenantRequestRepo,
                                  LeaseRequestRepository leaseRequestRepo) {
        this.tenantRepo = tenantRepo;
        this.userRepo = userRepo;
        this.leaseService = leaseService;
        this.unitRepo = unitRepo;
        this.workOrderRepository = workOrderRepository;
        this.billingService = billingService;
        this.passwordEncoder = passwordEncoder;
        this.tenantRequestRepo = tenantRequestRepo;
        this.leaseRequestRepo = leaseRequestRepo;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        String email = auth.getName().toLowerCase().trim();
        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
        if (tenantId == null) return "redirect:/login?error=true";

        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
        if (tenant == null) return "redirect:/login?error=true";
        model.addAttribute("tenant", tenant);

        model.addAttribute("lease", null);
        model.addAttribute("unit", null);
        model.addAttribute("propertyName", "Greenwood Residential Complex");
        model.addAttribute("propertyAddress", "742 Evergreen Terrace, Coimbatore");
        
        // FETCH REAL HISTORICAL COMPLAINTS FOR THIS TENANT
        List<WorkOrder> tenantComplaints = workOrderRepository.findAll().stream()
                .filter(w -> w.getTenantId() != null && w.getTenantId().longValue() == tenantId.longValue())
                .toList();
        model.addAttribute("complaints", tenantComplaints);

        // ✅ FETCH DYNAMIC ACCOUNTANT INVOICES AND SEND THEM TO THE HTML VIEW
        List<Invoice> tenantInvoices = billingService.getInvoicesForTenant(tenantId);
        model.addAttribute("invoices", tenantInvoices);

        List<Lease> allLeases = leaseService.getAllLeases();
        Lease activeLease = allLeases.stream()
                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
                .findFirst()
                .orElse(null);

        if (activeLease != null) {
            model.addAttribute("lease", activeLease);
            if (activeLease.getUnitId() != null) {
                Unit unitObj = unitRepo.findByIdWithProperty(activeLease.getUnitId()).orElse(null);
                if (unitObj != null) {
                    model.addAttribute("unit", unitObj);
                    if (unitObj.getProperty() != null) {
                        model.addAttribute("propertyName", unitObj.getProperty().getName());
                        model.addAttribute("propertyAddress", unitObj.getProperty().getAddress() + ", " + unitObj.getProperty().getCity());
                    }
                }
            }
        } else {
            // No lease — find the unit they originally requested
            List<TenantRequest> tenantRequests = tenantRequestRepo.findAll().stream()
                    .filter(r -> r.getEmail() != null && r.getEmail().equalsIgnoreCase(tenant.getEmail()))
                    .toList();
            TenantRequest originalRequest = tenantRequests.isEmpty() ? null : tenantRequests.get(tenantRequests.size() - 1);
            if (originalRequest != null && originalRequest.getUnitId() != null) {
                Unit requestedUnit = unitRepo.findByIdWithProperty(originalRequest.getUnitId()).orElse(null);
                model.addAttribute("requestedUnit", requestedUnit);
                if (requestedUnit != null && requestedUnit.getProperty() != null) {
                    model.addAttribute("requestedProperty", requestedUnit.getProperty());
                }
            }
            // Check if tenant already submitted a lease request
            List<LeaseRequest> existingLeaseRequests = leaseRequestRepo.findByTenantId(tenantId);
            LeaseRequest pendingLeaseRequest = existingLeaseRequests.stream()
                    .filter(lr -> lr.getStatus() == com.realestate.leasetenant.enums.RequestStatus.PENDING)
                    .findFirst().orElse(null);
            model.addAttribute("pendingLeaseRequest", pendingLeaseRequest);

            // Also check for approved lease request (lease not yet created by agent)
            LeaseRequest approvedLeaseRequest = existingLeaseRequests.stream()
                    .filter(lr -> lr.getStatus() == com.realestate.leasetenant.enums.RequestStatus.APPROVED)
                    .findFirst().orElse(null);
            model.addAttribute("approvedLeaseRequest", approvedLeaseRequest);
        }
        return "user/tenant_dashboard"; // Maps directly to your template view
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        String email = auth.getName().toLowerCase().trim();
        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
        if (tenantId == null) return "redirect:/login?error=true";

        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
        if (tenant == null) return "redirect:/login?error=true";
        model.addAttribute("tenant", tenant);

        model.addAttribute("lease", null);
        model.addAttribute("unit", null);
        model.addAttribute("propertyName", "Greenwood Heights Residency Hub");
        model.addAttribute("propertyAddress", "742 Evergreen Terrace, Coimbatore");

        List<Lease> allLeases = leaseService.getAllLeases();
        Lease activeLease = allLeases.stream()
                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
                .findFirst()
                .orElse(null);

        if (activeLease != null) {
            model.addAttribute("lease", activeLease);
            if (activeLease.getUnitId() != null) {
                Unit unitObj = unitRepo.findByIdWithProperty(activeLease.getUnitId()).orElse(null);
                if (unitObj != null) {
                    model.addAttribute("unit", unitObj);
                    if (unitObj.getProperty() != null) {
                        model.addAttribute("propertyName", unitObj.getProperty().getName());
                        model.addAttribute("propertyAddress", unitObj.getProperty().getAddress() + ", " + unitObj.getProperty().getCity());
                    }
                }
            }
        }
        return "user/tenant_profile";
    }

    @GetMapping("/checkout")
    public String checkout(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        String email = auth.getName().toLowerCase().trim();
        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
        if (tenantId == null) return "redirect:/login?error=true";

        Tenant tenant = tenantRepo.findById(tenantId).orElse(null);
        if (tenant == null) return "redirect:/login?error=true";
        model.addAttribute("tenant", tenant);

        List<Lease> allLeases = leaseService.getAllLeases();
        Lease activeLease = allLeases.stream()
                .filter(l -> l != null && l.getTenantId() != null && l.getTenantId().intValue() == tenantId.intValue())
                .findFirst()
                .orElse(null);

        if (activeLease == null) {
            return "redirect:/tenant/dashboard"; 
        }

        model.addAttribute("lease", activeLease);
        return "user/tenant_checkout"; 
    }

    @PostMapping("/complaints/register")
    public String registerComplaint(@RequestParam("unitId") Long unitId,
                                    @RequestParam("tenantId") Long tenantId,
                                    @RequestParam("description") String description,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";

        WorkOrder workOrder = new WorkOrder();
        workOrder.setUnitId(unitId);
        workOrder.setTenantId(tenantId);
        workOrder.setDescription(description);
        workOrder.setStatus(WorkOrder.Status.OPEN);
        workOrder.setReportedOn(java.time.LocalDateTime.now());
        workOrder.setPriority(null); 

        try {
            workOrderRepository.save(workOrder);
            ra.addFlashAttribute("success", "Support ticket filed! Pending Central Maintenance Team structural evaluation review 🛠️");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Failed to file ticket: " + ex.getMessage());
        }
        return "redirect:/tenant/dashboard";
    }

    // ✅ CHANGE PASSWORD FROM TENANT PROFILE
    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";

        String email = auth.getName().toLowerCase().trim();
        UserCredential user = userRepo.findByEmail(email).orElse(null);

        if (user == null) {
            ra.addFlashAttribute("error", "User not found.");
            return "redirect:/tenant/profile";
        }

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            ra.addFlashAttribute("error", "Current password is incorrect.");
            return "redirect:/tenant/profile";
        }

        // Validate new password
        if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 20
                || !newPassword.matches(".*[A-Z].*")
                || !newPassword.matches(".*[0-9].*")
                || !newPassword.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            ra.addFlashAttribute("error", "New password must be 8-20 characters with at least one uppercase letter, one number, and one special character.");
            return "redirect:/tenant/profile";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
        ra.addFlashAttribute("success", "Password changed successfully! ✅");
        return "redirect:/tenant/profile";
    }

    // ✅ LEASE REQUEST SUBMISSION BY TENANT
    @PostMapping("/lease-request")
    public String submitLeaseRequest(@RequestParam("unitId") Integer unitId,
                                     @RequestParam("propertyId") Integer propertyId,
                                     @RequestParam("startDate") String startDate,
                                     @RequestParam("endDate") String endDate,
                                     @RequestParam("signature") String signature,
                                     @RequestParam(value = "termsAccepted", required = false) Boolean termsAccepted,
                                     Authentication auth,
                                     RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";

        String email = auth.getName().toLowerCase().trim();
        Integer tenantId = userRepo.findByEmail(email).map(UserCredential::getTenantId).orElse(null);
        if (tenantId == null) return "redirect:/login?error=true";

        if (termsAccepted == null || !termsAccepted) {
            ra.addFlashAttribute("error", "You must accept all terms and conditions to submit a lease request.");
            return "redirect:/tenant/dashboard";
        }

        LeaseRequest leaseRequest = new LeaseRequest();
        leaseRequest.setTenantId(tenantId);
        leaseRequest.setUnitId(unitId);
        leaseRequest.setPropertyId(propertyId);
        leaseRequest.setStartDate(java.time.LocalDate.parse(startDate));
        leaseRequest.setEndDate(java.time.LocalDate.parse(endDate));
        leaseRequest.setTenantSignature(signature);
        leaseRequest.setTermsAccepted(true);
        leaseRequest.setStatus(com.realestate.leasetenant.enums.RequestStatus.PENDING);
        leaseRequest.setSubmittedOn(java.time.LocalDateTime.now());

        leaseRequestRepo.save(leaseRequest);
        ra.addFlashAttribute("success", "Lease request submitted successfully! Your request is under review by the lease agent. 📋");
        return "redirect:/tenant/dashboard";
    }
}