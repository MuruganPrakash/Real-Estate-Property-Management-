//package com.realestate.leasetenant.controller;
//
//import java.util.List;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import com.realestate.leasetenant.dto.LeaseCreateDTO;
//import com.realestate.leasetenant.dto.LeaseRenewDTO;
//import com.realestate.leasetenant.model.Lease;
//import com.realestate.leasetenant.service.LeaseService;
//import jakarta.validation.Valid;
//import jakarta.validation.constraints.Positive;
//
//@RestController
//@RequestMapping("/api/leases")
//public class LeaseController {
//
//    private final LeaseService leaseService;
//
//    public LeaseController(LeaseService leaseService) {
//        this.leaseService = leaseService;
//    }
//
//    @PostMapping
//    public ResponseEntity<Lease> createLease(@Valid @RequestBody LeaseCreateDTO dto) {
//        return ResponseEntity.ok(leaseService.createLease(dto));
//    }
//
//    @PutMapping("/{leaseId}/renew")
//    public ResponseEntity<Lease> renewLease(
//            @PathVariable @Positive Integer leaseId,
//            @Valid @RequestBody LeaseRenewDTO dto) {
//        return ResponseEntity.ok(leaseService.renewLease(leaseId, dto));
//    }
//
//    @PutMapping("/{leaseId}/terminate")
//    public ResponseEntity<Lease> terminateLease(@PathVariable @Positive Integer leaseId) {
//        return ResponseEntity.ok(leaseService.terminateLease(leaseId));
//    }
//
//    @GetMapping("/{leaseId}")
//    public ResponseEntity<Lease> getLeaseDetails(@PathVariable @Positive Integer leaseId) {
//        return ResponseEntity.ok(leaseService.getLeaseDetails(leaseId));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<Lease>> getAllLeases() {
//        return ResponseEntity.ok(leaseService.getAllLeases());
//    }
//}