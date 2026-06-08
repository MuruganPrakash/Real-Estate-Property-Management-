//package com.realestate.leasetenant.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import jakarta.validation.Valid;
//
//import org.springframework.data.domain.Page;
//
//import com.realestate.leasetenant.dto.WorkOrderDTO;
//import com.realestate.leasetenant.model.WorkOrder;
//import com.realestate.leasetenant.model.Technician;
//import com.realestate.leasetenant.repository.TechnicianRepository;
//import com.realestate.leasetenant.service.WorkOrderService;
//import com.realestate.leasetenant.exception.BadRequestException;
//
//import org.springframework.beans.factory.annotation.Value;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/maintenance")
//@CrossOrigin(origins = "*")
//public class WorkOrderController {
//
//    @Autowired
//    private WorkOrderService workOrderService;
//
//    @Autowired
//    private TechnicianRepository technicianRepository;
//
//    // ✅ Inject active profile
//    @Value("${spring.profiles.active:}")
//    private String activeProfile;
//
//    // ✅ Submit Work Order
//    @PostMapping("/submit")
//    public ResponseEntity<WorkOrder> submitRequest(
//            @Valid @RequestBody WorkOrderDTO workOrderDto) {
//
//        return ResponseEntity.ok(
//                workOrderService.submitRequest(workOrderDto)
//        );
//    }
//
//    // ✅ Assign Technician
//    @PatchMapping("/assign/{id}")
//    public ResponseEntity<WorkOrder> assignTechnician(
//            @PathVariable Long id,
//            @RequestParam Integer technicianId) {
//
//        return ResponseEntity.ok(
//                workOrderService.assignTechnician(id, technicianId)
//        );
//    }
//
//    // ✅ Update Status
//    @PatchMapping("/update-status/{id}")
//    public ResponseEntity<WorkOrder> updateWorkOrderStatus(
//            @PathVariable Long id,
//            @RequestParam WorkOrder.Status status,
//            @RequestParam(required = false) String notes) {
//
//        return ResponseEntity.ok(
//                workOrderService.updateStatus(id, status, notes)
//        );
//    }
//
//    // ✅ Pagination endpoint
//    @GetMapping("/history")
//    public ResponseEntity<Page<WorkOrder>> getWorkOrderHistory(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size) {
//
//        return ResponseEntity.ok(
//                workOrderService.getWorkOrderHistory(page, size)
//        );
//    }
//
//    // ✅ ✅ SECURE SEED ENDPOINT (FIXED PROPERLY)
//    @PostMapping("/technicians/seed")
//    public ResponseEntity<String> seedTechnicians(
//            @RequestBody List<Technician> techs) {
//
//        // ✅ Allow ONLY dev/test environments
//        if (!activeProfile.equals("dev") && !activeProfile.equals("test")) {
//            throw new BadRequestException("Seeding is disabled in production environment");
//        }
//
//        technicianRepository.saveAll(techs);
//        return ResponseEntity.ok("Technicians added successfully!");
//    }
//}
