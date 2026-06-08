package com.realestate.leasetenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.WorkOrder;
import com.realestate.leasetenant.model.Technician;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.TechnicianRepository;
import com.realestate.leasetenant.repository.WorkOrderRepository;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.UserCredentialRepository;
import com.realestate.leasetenant.service.WorkOrderService;
import com.realestate.leasetenant.service.EmailService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/maintenance")
public class MTeamController {

    @Autowired private WorkOrderService workOrderService;
    @Autowired private WorkOrderRepository workOrderRepository;
    @Autowired private TechnicianRepository technicianRepository;
    @Autowired private TenantRepository tenantRepo;
    @Autowired private UserCredentialRepository userRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmailService emailService;

    @GetMapping("/dashboard")
    public String centralDashboard(Model model) {
        List<WorkOrder> allOrders = workOrderRepository.findAll();
        List<Technician> technicians = technicianRepository.findAll();

        long totalComplaints = allOrders.size();
        long completedCount = allOrders.stream().filter(o -> o.getStatus() == WorkOrder.Status.COMPLETED).count();
        long assignedCount = allOrders.stream().filter(o -> o.getStatus() == WorkOrder.Status.IN_PROGRESS).count();
        long unassignedCount = allOrders.stream().filter(o -> o.getStatus() == WorkOrder.Status.OPEN).count();

        List<WorkOrder> sortedOrders = allOrders.stream()
                .sorted(Comparator.comparing(WorkOrder::getPriority, Comparator.nullsFirst(Comparator.naturalOrder())).reversed()
                        .thenComparing(WorkOrder::getReportedOn, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        model.addAttribute("workOrders", sortedOrders);
        model.addAttribute("technicians", technicians);
        model.addAttribute("totalComplaints", totalComplaints);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("assignedCount", assignedCount);
        model.addAttribute("unassignedCount", unassignedCount);

        return "module3/mteam_dashboard";
    }

    @GetMapping("/callin")
    public String callinPage(Model model) {
        List<WorkOrder> recent = workOrderRepository.findAll().stream()
                .sorted(Comparator.comparing(WorkOrder::getReportedOn, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .collect(Collectors.toList());
        model.addAttribute("recentOrders", recent);
        return "module3/callin_request";
    }

    @GetMapping("/specialists")
    public String specialistsPage(Model model) {
        List<Technician> technicians = technicianRepository.findAll();
        model.addAttribute("technicians", technicians);
        model.addAttribute("totalTechnicians", technicians.size());
        model.addAttribute("availableCount", technicians.stream().filter(Technician::getIsAvailable).count());
        model.addAttribute("busyCount", technicians.stream().filter(t -> !t.getIsAvailable()).count());
        List<WorkOrder> openOrders = workOrderRepository.findAll().stream()
                .filter(o -> o.getStatus() == WorkOrder.Status.OPEN)
                .sorted(Comparator.comparing(WorkOrder::getReportedOn, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        model.addAttribute("openOrders", openOrders);
        return "module3/specialists";
    }

    @GetMapping("/history")
    public String historyPage(Model model) {
        List<WorkOrder> allOrders = workOrderRepository.findAll().stream()
                .sorted(Comparator.comparing(WorkOrder::getReportedOn, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        model.addAttribute("allOrders", allOrders);
        return "module3/history";
    }

    // ✅ NEW: Add Technician and Auto-Generate Portal Credentials with Mock Email Dispatch
    @PostMapping("/technician/add")
    public String addTechnician(@RequestParam("name") String name,
                                @RequestParam("email") String email,
                                @RequestParam("specialty") String specialty,
                                @RequestParam("phoneNumber") String phoneNumber,
                                RedirectAttributes ra) {
        try {
            if (technicianRepository.findAll().stream().anyMatch(t -> t.getEmail().equalsIgnoreCase(email))) {
                ra.addFlashAttribute("error", "Failed: A technician with this email address already exists.");
                return "redirect:/maintenance/specialists";
            }

            // 1. Save Technician Profile
            Technician tech = new Technician();
            tech.setName(name);
            tech.setEmail(email.toLowerCase().trim());
            tech.setSpecialty(specialty);
            tech.setPhoneNumber(phoneNumber);
            tech.setIsAvailable(true);
            technicianRepository.save(tech);

            // 2. Generate Temporary Password String
            String rawTempPassword = UUID.randomUUID().toString().substring(0, 8);

            // 3. Create Corresponding System Credentials User Row
            UserCredential creds = new UserCredential();
            creds.setEmail(email.toLowerCase().trim());
            creds.setPassword(passwordEncoder.encode(rawTempPassword));
            creds.setRole("ROLE_TECHNICIAN");
            creds.setActive(true);
            creds.setTemporaryPassword(true); // Forces password change on first login
            userRepo.save(creds);

            // 4. Print credentials to console
            System.out.println("=================================================");
            System.out.println("🔑 TECHNICIAN CREDENTIALS GENERATED");
            System.out.println("Name: " + name);
            System.out.println("Email/Username: " + email);
            System.out.println("Temporary Password: " + rawTempPassword);
            System.out.println("Role: ROLE_TECHNICIAN");
            System.out.println("=================================================");

            // 5. Send real email with credentials
            emailService.sendStaffCredentials(email.toLowerCase().trim(), rawTempPassword, "TECHNICIAN");

            ra.addFlashAttribute("success", "Technician '" + name + "' registered! Access credentials generated and transmitted successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error provisioning personnel: " + e.getMessage());
        }
        return "redirect:/maintenance/specialists";
    }

    @PostMapping("/ticket/manual-register")
    public String registerManualComplaint(@RequestParam("unitId") Long unitId,
                                          @RequestParam(value = "tenantId", required = false) Long tenantId,
                                          @RequestParam("description") String description,
                                          RedirectAttributes ra) {
        WorkOrder manualOrder = new WorkOrder();
        manualOrder.setUnitId(unitId);
        manualOrder.setTenantId(tenantId);
        manualOrder.setDescription("[MANUAL CALL-IN] " + description);
        manualOrder.setStatus(WorkOrder.Status.OPEN);
        manualOrder.setPriority(null);
        manualOrder.setReportedOn(LocalDateTime.now());

        try {
            workOrderRepository.save(manualOrder);
            ra.addFlashAttribute("success", "Call-in complaint logged successfully! Assigned ID: #WO-" + manualOrder.getWorkOrderId());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to log complaint: " + e.getMessage());
        }
        return "redirect:/maintenance/callin";
    }

    @GetMapping("/ticket/detail/{id}")
    @ResponseBody
    public WorkOrderDetailsResponse getTicketDetails(@PathVariable Long id) {
        WorkOrder order = workOrderRepository.findById(id).orElseThrow(() -> new RuntimeException("Not Found"));
        String tenantName = "Walk-In Resident / Unregistered";
        if (order.getTenantId() != null) {
            Tenant t = tenantRepo.findById(order.getTenantId().intValue()).orElse(null);
            if (t != null) tenantName = t.getFirstName() + " " + t.getLastName();
        }
        return new WorkOrderDetailsResponse(order, tenantName);
    }

    @PostMapping("/ticket/priority/{id}")
    public String evaluatePriority(@PathVariable Long id, @RequestParam("priority") WorkOrder.Priority priority, RedirectAttributes ra) {
        try {
            WorkOrder order = workOrderRepository.findById(id).orElseThrow(() -> new RuntimeException("Not Found"));
            order.setPriority(priority);
            workOrderRepository.save(order);
            ra.addFlashAttribute("success", "Ticket #" + id + " triage complete! Priority set to: " + priority);
        } catch (Exception e) { ra.addFlashAttribute("error", "Error: " + e.getMessage()); }
        return "redirect:/maintenance/dashboard";
    }

    @PostMapping("/ticket/assign")
    public String assignTask(@RequestParam("workOrderId") Long workOrderId, @RequestParam("technicianId") Integer technicianId, RedirectAttributes ra) {
        try {
            workOrderService.assignTechnician(workOrderId, technicianId);
            ra.addFlashAttribute("success", "Ticket #" + workOrderId + " successfully assigned to Field Tech #" + technicianId);
        } catch (Exception e) { ra.addFlashAttribute("error", "Allocation rejection: " + e.getMessage()); }
        return "redirect:/maintenance/specialists";
    }

    private static class WorkOrderDetailsResponse {
        public WorkOrder order;
        public String tenantName;
        public WorkOrderDetailsResponse(WorkOrder order, String tenantName) { this.order = order; this.tenantName = tenantName; }
    }
}