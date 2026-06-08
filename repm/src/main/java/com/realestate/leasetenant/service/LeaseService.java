package com.realestate.leasetenant.service;

import java.util.List;
import com.realestate.leasetenant.dto.LeaseCreateDTO;
import com.realestate.leasetenant.dto.LeaseRenewDTO;
import com.realestate.leasetenant.model.Lease;

public interface LeaseService {

    Lease createLease(LeaseCreateDTO dto);

    Lease renewLease(Integer leaseId, LeaseRenewDTO lease);

    Lease terminateLease(Integer leaseId);

    Lease getLeaseDetails(Integer leaseId);

    List<Lease> getAllLeases();
}