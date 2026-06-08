package com.realestate.leasetenant.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.security.Principal;
import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.leasetenant.dto.LeaseCreateDTO;
import com.realestate.leasetenant.dto.LeaseRenewDTO;
import com.realestate.leasetenant.enums.LeaseStatus;
import com.realestate.leasetenant.enums.RequestStatus;
import com.realestate.leasetenant.enums.TenantStatus;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.TenantRequest;
import com.realestate.leasetenant.model.LeaseRequest;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.TenantRequestRepository;
import com.realestate.leasetenant.repository.UnitRepository;
import com.realestate.leasetenant.repository.LeaseRequestRepository;
import com.realestate.leasetenant.service.TenantOnboardingService;
import com.realestate.leasetenant.service.LeaseService;
import com.realestate.leasetenant.service.TenantService;

@Controller
@RequestMapping("/agent")
public class AgentController {

    private final TenantRequestRepository requestRepo;
    private final TenantRepository tenantRepo;
    private final TenantOnboardingService onboardingService; 
    private final LeaseService leaseService;
    private final UnitRepository unitRepo;
    private final TenantService tenantService;
    private final LeaseRequestRepository leaseRequestRepo;

    public AgentController(
            TenantRequestRepository requestRepo,
            TenantRepository tenantRepo,
            TenantOnboardingService onboardingService,
            LeaseService leaseService,
            UnitRepository unitRepo,
            TenantService tenantService,
            LeaseRequestRepository leaseRequestRepo) {

        this.requestRepo = requestRepo;
        this.tenantRepo = tenantRepo;
        this.onboardingService = onboardingService;
        this.leaseService = leaseService;
        this.unitRepo = unitRepo;
        this.tenantService = tenantService;
        this.leaseRequestRepo = leaseRequestRepo;
    }

    // ==========================================
    // 📥 PATH 1: WORKFLOW APPLICATIONS MANAGER
    // ==========================================

    @GetMapping("/requests")
    public String viewRequests(
            @RequestParam(value = "status", required = false, defaultValue = "ALL") String status, 
            Model model) {
        
        List<TenantRequest> resolvedRequests;
        List<TenantRequest> baseRequests = requestRepo.findAll();
        
 List<TenantRequest> updatedTenants = new ArrayList<TenantRequest>();
        
        for(int i=0;i<baseRequests.size();i++) {
        	TenantRequest t = baseRequests.get(i);
        	t.setPhone("+91"+t.getPhone());
        	updatedTenants.add(t);
        }
        baseRequests = updatedTenants;
        System.out.println(baseRequests);

        if (status == null || "ALL".equalsIgnoreCase(status)) {
            resolvedRequests = baseRequests;
        } else {
            final String normalizedStatus = status.trim().toUpperCase();
            resolvedRequests = baseRequests.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().name().equals(normalizedStatus))
                    .map(r -> {return new TenantRequest(r.getRequestId(),r.getFirstName(),r.getLastName(),r.getEmail(),"+91 "+r.getPhone(),r.getPropertyId(),r.getUnitId(),r.getStatus(),r.getRequestedOn());})
                    .collect(Collectors.toList());
        }

        model.addAttribute("requests", resolvedRequests);
        model.addAttribute("currentFilter", status.toUpperCase());
        return "agent_requests";
    }

    @Transactional
    @GetMapping("/approve")
    public String approve(@RequestParam("requestId") int requestId, RedirectAttributes ra) {
        TenantRequest req = requestRepo.findById(requestId).orElse(null);

        if (req != null && req.getStatus() != RequestStatus.APPROVED) {
            
            // 🚨 UNIQUE PROTECTION GATEWAY: Blocks double approvals and index collisions proactively
            if (tenantRepo.existsByEmail(req.getEmail().toLowerCase().trim())) {
                ra.addFlashAttribute("error", "Aborted: A tenant profile with the email " + req.getEmail() + " already exists in the system registry! ❌");
                return "redirect:/agent/requests";
            }

            Tenant tenant = new Tenant();
            tenant.setFirstName(req.getFirstName());
            tenant.setLastName(req.getLastName());
            tenant.setEmail(req.getEmail());
            tenant.setPhone(req.getPhone());
            
            onboardingService.onboardTenant(tenant);

            req.setStatus(RequestStatus.APPROVED);
            requestRepo.save(req);
            ra.addFlashAttribute("message", "Online application approved! Temporary system keys dispatched safely to " + req.getEmail() + " ✅");
        }
        return "redirect:/agent/requests";
    }

    // ==========================================
    // 👥 PATH 2: GLOBAL TENANT MANAGEMENT & FORM UPDATES
    // ==========================================

    @GetMapping("/tenants")
    public String tenants(
            @RequestParam(value = "status", required = false, defaultValue = "ALL") String status, 
            Model model) {
        
        List<Tenant> baseTenants = tenantRepo.findAll();
        List<Tenant> filteredTenants;

        if (status == null || "ALL".equalsIgnoreCase(status)) {
            filteredTenants = baseTenants;
        } else {
            final String targetStatus = status.trim().toUpperCase();
            filteredTenants = baseTenants.stream()
                    .filter(t -> t.getStatus() != null && t.getStatus().name().equals(targetStatus))
                    .collect(Collectors.toList());
        }

        model.addAttribute("tenants", filteredTenants);
        model.addAttribute("currentTenantFilter", status.toUpperCase()); 
        return "tenant_list";
    }

    @PostMapping("/tenants/add")
    public String addNewTenantDirectly(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone, 
            RedirectAttributes ra) {

        if (tenantRepo.existsByEmail(email.toLowerCase().trim())) {
            ra.addFlashAttribute("error", "Failed to add: Profile email is already registered! ❌");
            return "redirect:/agent/tenants";
        }

        Tenant tenant = new Tenant();
        tenant.setFirstName(firstName);
        tenant.setLastName(lastName);
        tenant.setEmail(email);
        tenant.setPhone(phone);

        onboardingService.onboardTenant(tenant);

        ra.addFlashAttribute("message", "Manual profile integration complete! Temporary parameters dispatched safely to " + email.trim() + " 🚀");
        return "redirect:/agent/tenants";
    }

    @Transactional(readOnly = true)
    @GetMapping("/tenant")
    public String tenantDetail(@RequestParam("id") int id, Model model) {
        Tenant tenant = tenantRepo.findById(id).orElse(null);
        model.addAttribute("tenant", tenant);

        if (tenant != null) {
            List<Lease> allLeases = leaseService.getAllLeases();
            Lease activeLease = allLeases.stream()
                    .filter(l -> l.getTenantId() != null && l.getTenantId().intValue() == id)
                    .findFirst()
                    .orElse(null);
            model.addAttribute("lease", activeLease);

            Integer targetUnitId = tenant.getCurrentUnitId();
            if (targetUnitId == null && activeLease != null) {
                targetUnitId = activeLease.getUnitId(); 
            }

            if (targetUnitId != null) {
                Unit unitObject = unitRepo.findByIdWithProperty(targetUnitId).orElse(null);
                if (unitObject != null) {
                    model.addAttribute("unit", unitObject);
                    Property propertyObject = unitObject.getProperty();
                    if (propertyObject != null) {
                        model.addAttribute("property", propertyObject);
                    }
                }
            }
        }
        return "tenant_detail";
    }

    @GetMapping("/edit-tenant")
    public String editTenant(@RequestParam int id, Model model) {
        model.addAttribute("tenant", tenantRepo.findById(id).orElse(null));
        return "edit_tenant";
    }

    @PostMapping("/update-tenant")
    public String updateTenant(@RequestParam("tenantId") int id, @ModelAttribute Tenant formTenant, RedirectAttributes ra) {
        try {
            tenantService.updateTenant(id, formTenant);
            ra.addFlashAttribute("message", "Occupant profile coordinates modified successfully! 🎯");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to update profile: " + e.getMessage() + " ❌");
        }
        return "redirect:/agent/tenant?id=" + id;
    }

    @PostMapping("/tenants/update-status")
    public String handleTenantStatusOverride(@RequestParam("id") int id, @RequestParam("status") TenantStatus status, RedirectAttributes ra) {
        Tenant tenant = tenantRepo.findById(id).orElse(null);
        if (tenant != null) {
            tenant.setStatus(status);
            tenantRepo.save(tenant);
            ra.addFlashAttribute("message", "Profile operational tracking state set to " + status + " for Tenant ID #" + id + " 🎯");
        }
        return "redirect:/agent/tenants";
    }

    // ==========================================
    // 🏠 DAY 3 & DAY 4 MANAGEMENT PIPELINES
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("totalRequests", requestRepo.count());
        model.addAttribute("totalTenants", tenantRepo.count());
        String currentAgentEmail = (principal != null) ? principal.getName() : "agent@gmail.com";
        model.addAttribute("agentEmail", currentAgentEmail);

        // Pending requests for the dashboard queue
        List<TenantRequest> pendingRequests = requestRepo.findAll().stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING)
                .collect(Collectors.toList());
        model.addAttribute("pendingRequests", pendingRequests);

        return "agent_dashboard";
    }

    @GetMapping("/leases")
    public String leases(@RequestParam(value = "status", required = false) String status, Model model) {
        List<Lease> leases = leaseService.getAllLeases();
        
        if (status != null && !status.trim().isEmpty()) {
            final String targetStatus = status.trim().toUpperCase();
            leases = leases.stream()
                    .filter(l -> l.getLeaseStatus() != null && l.getLeaseStatus().name().equals(targetStatus))
                    .collect(Collectors.toList());
        }
        
        model.addAttribute("leases", leases);
        model.addAttribute("statuses", LeaseStatus.values());
        return "leases";
    }

    @GetMapping("/leases/new-agreement")
    public String createLeaseForm(Model model) {
        model.addAttribute("lease", new LeaseCreateDTO());
        model.addAttribute("tenants", tenantRepo.findAll());
        model.addAttribute("units", unitRepo.findAll());
        return "create_lease";
    }

    @PostMapping("/leases/create")
    public String createLease(@ModelAttribute LeaseCreateDTO dto, RedirectAttributes ra) {
        leaseService.createLease(dto);
        ra.addFlashAttribute("success", "Lease created successfully ✅");
        return "redirect:/agent/leases";
    }

    @Transactional(readOnly = true)
    @GetMapping("/leases/{id}")
    public String leaseDetail(@PathVariable int id, Model model) {
        Lease leaseDetails = leaseService.getLeaseDetails(id);
        model.addAttribute("lease", leaseDetails);

        if (leaseDetails != null) {
            if (leaseDetails.getTenantId() != null) {
                tenantRepo.findById(leaseDetails.getTenantId()).ifPresent(t -> model.addAttribute("tenant", t));
            }

            if (leaseDetails.getUnitId() != null) {
                Unit unitObject = unitRepo.findByIdWithProperty(leaseDetails.getUnitId()).orElse(null);
                if (unitObject != null) {
                    model.addAttribute("unit", unitObject);
                    Property propertyObject = unitObject.getProperty();
                    if (propertyObject != null) {
                        model.addAttribute("property", propertyObject);
                    }
                }
            }
        }
        return "lease_detail";
    }

    @Transactional(readOnly = true)
    @GetMapping("/leases/{id}/renew")
    public String showRenewLeaseForm(@PathVariable int id, Model model) {
        Lease leaseDetails = leaseService.getLeaseDetails(id);
        model.addAttribute("lease", leaseDetails);
        
        LeaseRenewDTO renewFormDto = new LeaseRenewDTO();
        if (leaseDetails != null) {
            if (leaseDetails.getMonthlyRent() != null) {
                renewFormDto.setRevisedRent(BigDecimal.valueOf(leaseDetails.getMonthlyRent().doubleValue()));
            }

            if (leaseDetails.getTenantId() != null) {
                tenantRepo.findById(leaseDetails.getTenantId()).ifPresent(t -> model.addAttribute("tenant", t));
            }
        }
        model.addAttribute("renew", renewFormDto);
        
        return "lease_edit";
    }

    @PostMapping("/leases/{id}/renew")
    public String renewLease(@PathVariable int id, @ModelAttribute("renew") LeaseRenewDTO dto, RedirectAttributes ra) {
        try {
            leaseService.renewLease(id, dto);
            ra.addFlashAttribute("success", "Lease contract configurations processed and updated successfully! 🔄");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Action execution aborted: " + e.getMessage());
        }
        return "redirect:/agent/leases/" + id;
    }

    @PostMapping("/leases/{id}/terminate")
    public String terminateLease(@PathVariable int id, RedirectAttributes ra) {
        try {
            leaseService.terminateLease(id);
            ra.addFlashAttribute("success", "Lease terminated successfully 🛑");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Termination action failed: " + e.getMessage());
        }
        return "redirect:/agent/leases/" + id;
    }

    // ==========================================
    // 📋 PATH 5: LEASE REQUESTS FROM TENANTS
    // ==========================================

    @GetMapping("/lease-requests")
    public String viewLeaseRequests(Model model) {
        List<LeaseRequest> allLeaseRequests = leaseRequestRepo.findAll();
        model.addAttribute("leaseRequests", allLeaseRequests);

        // Enrich with tenant and unit info
        for (LeaseRequest lr : allLeaseRequests) {
            // We'll pass maps via model for the template
        }
        model.addAttribute("tenants", tenantRepo.findAll());
        model.addAttribute("units", unitRepo.findAll());
        return "agent_lease_requests";
    }

    @GetMapping("/lease-requests/create-lease")
    public String createLeaseFromRequest(@RequestParam("leaseRequestId") int leaseRequestId, Model model) {
        LeaseRequest lr = leaseRequestRepo.findById(leaseRequestId).orElse(null);
        if (lr == null) return "redirect:/agent/lease-requests";

        LeaseCreateDTO dto = new LeaseCreateDTO();
        dto.setTenantId(lr.getTenantId());
        dto.setUnitId(lr.getUnitId());
        dto.setStartDate(lr.getStartDate());
        dto.setEndDate(lr.getEndDate());

        // Auto-fetch monthly rent from unit
        Unit unit = unitRepo.findById(lr.getUnitId()).orElse(null);
        if (unit != null && unit.getMonthlyRent() != null) {
            dto.setMonthlyRent(unit.getMonthlyRent());
        }

        model.addAttribute("lease", dto);
        model.addAttribute("tenants", tenantRepo.findAll());
        model.addAttribute("units", unitRepo.findAll());
        model.addAttribute("fromLeaseRequest", true);
        model.addAttribute("leaseRequestId", leaseRequestId);
        return "create_lease";
    }

    @PostMapping("/lease-requests/approve")
    public String approveLeaseRequest(@RequestParam("leaseRequestId") int leaseRequestId, RedirectAttributes ra) {
        LeaseRequest lr = leaseRequestRepo.findById(leaseRequestId).orElse(null);
        if (lr != null && lr.getStatus() == RequestStatus.PENDING) {
            lr.setStatus(RequestStatus.APPROVED);
            leaseRequestRepo.save(lr);
            ra.addFlashAttribute("success", "Lease request #" + leaseRequestId + " approved! You can now create the lease from the Leases section using the tenant's specified dates. ✅");
        }
        return "redirect:/agent/lease-requests";
    }

    @PostMapping("/lease-requests/reject")
    public String rejectLeaseRequest(@RequestParam("leaseRequestId") int leaseRequestId, RedirectAttributes ra) {
        LeaseRequest lr = leaseRequestRepo.findById(leaseRequestId).orElse(null);
        if (lr != null && lr.getStatus() == RequestStatus.PENDING) {
            lr.setStatus(RequestStatus.REJECTED);
            leaseRequestRepo.save(lr);
            ra.addFlashAttribute("success", "Lease request #" + leaseRequestId + " has been rejected. ❌");
        }
        return "redirect:/agent/lease-requests";
    }
}