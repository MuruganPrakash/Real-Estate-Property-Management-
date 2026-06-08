//package com.realestate.leasetenant.controller;
//
//import java.util.List;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import com.realestate.leasetenant.model.Tenant;
//import com.realestate.leasetenant.service.TenantService;
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api/tenants")
//public class TenantController {
//
//    private final TenantService tenantService;
//
//    public TenantController(TenantService tenantService) {
//        this.tenantService = tenantService;
//    }
//
//    @PostMapping
//    public ResponseEntity<Tenant> addTenant(@Valid @RequestBody Tenant tenant) {
//        Tenant savedTenant = tenantService.addTenant(tenant);
//        return new ResponseEntity<>(savedTenant, HttpStatus.CREATED);
//    }
//
//    @PutMapping("/{tenantId}")
//    public ResponseEntity<Tenant> updateTenant(
//            @PathVariable Integer tenantId,
//            @Valid @RequestBody Tenant tenant) {
//        Tenant updatedTenant = tenantService.updateTenant(tenantId, tenant);
//        return ResponseEntity.ok(updatedTenant);
//    }
//
//    @GetMapping("/{tenantId}")
//    public ResponseEntity<Tenant> getTenantProfile(@PathVariable Integer tenantId) {
//        return ResponseEntity.ok(tenantService.getTenantProfile(tenantId));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<Tenant>> getAllTenants() {
//        return ResponseEntity.ok(tenantService.getAllTenants());
//    }
//
//    @PutMapping("/{tenantId}/deactivate")
//    public ResponseEntity<String> deactivateTenant(@PathVariable Integer tenantId) {
//        tenantService.deactivateTenant(tenantId);
//        return ResponseEntity.ok("Tenant deactivated successfully");
//    }
//}