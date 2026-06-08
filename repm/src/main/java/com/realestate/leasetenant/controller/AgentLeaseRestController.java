package com.realestate.leasetenant.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.realestate.leasetenant.dto.LeaseRenewDTO;
import com.realestate.leasetenant.service.LeaseService;

@RestController
@RequestMapping("/api/agent/leases")
public class AgentLeaseRestController {

    private final LeaseService leaseService;

    public AgentLeaseRestController(LeaseService leaseService) {
        this.leaseService = leaseService;
    }

    @PutMapping("/{id}/renew")
    public ResponseEntity<String> renewLease(
            @PathVariable int id,
            @RequestBody LeaseRenewDTO dto) {
        leaseService.renewLease(id, dto);
        return ResponseEntity.ok("Lease renewed ✅");
    }
}