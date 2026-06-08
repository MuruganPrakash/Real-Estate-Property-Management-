package com.realestate.leasetenant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.WorkOrder;
import com.realestate.leasetenant.model.Technician;
import com.realestate.leasetenant.repository.TechnicianRepository;
import com.realestate.leasetenant.repository.WorkOrderRepository;
import com.realestate.leasetenant.service.WorkOrderService;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/technician")
public class TechPortalController {

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    @GetMapping("/dashboard")
    public String technicianDashboard(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        String loggedInEmail = auth.getName().toLowerCase().trim();

        // Safe, Case-Insensitive Lookup
        Technician tech = technicianRepository.findAll().stream()
                .filter(t -> t.getEmail() != null && t.getEmail().toLowerCase().trim().equals(loggedInEmail))
                .findFirst()
                .orElse(null);

        // Safeguard if profile row doesn't exist yet
        if (tech == null) {
            tech = new Technician();
            tech.setName("Field Technician (" + loggedInEmail + ")");
            tech.setEmail(loggedInEmail);
            tech.setSpecialty("General Maintenance");
            tech.setIsAvailable(true);
            tech.setTechnicianId(999); 
        }

        final Integer targetTechId = tech.getTechnicianId();
        List<WorkOrder> myTasks = workOrderRepository.findAll().stream()
                .filter(w -> w.getAssignedTechnicianId() != null && w.getAssignedTechnicianId().equals(targetTechId))
                .collect(Collectors.toList());

        long activeJobsCount = myTasks.stream().filter(t -> t.getStatus() == WorkOrder.Status.IN_PROGRESS).count();

        model.addAttribute("tech", tech);
        model.addAttribute("tasks", myTasks);
        model.addAttribute("activeJobsCount", activeJobsCount);

        // 🚨 FIXED VIEW PATH: Directs Thymeleaf straight into your module3 folder wrapper
        return "module3/tech_dashboard"; 
    }

    @PostMapping("/task/complete/{id}")
    public String completeTask(@PathVariable Long id,
                               @RequestParam("resolutionNotes") String resolutionNotes,
                               RedirectAttributes ra) {
        try {
            workOrderService.updateStatus(id, WorkOrder.Status.COMPLETED, resolutionNotes);
            ra.addFlashAttribute("success", "Work Order #" + id + " signed off successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to update work order: " + e.getMessage());
        }
        return "redirect:/technician/dashboard";
    }
}