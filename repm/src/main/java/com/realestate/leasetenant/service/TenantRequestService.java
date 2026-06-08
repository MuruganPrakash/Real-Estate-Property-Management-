package com.realestate.leasetenant.service;

import org.springframework.stereotype.Service;
import com.realestate.leasetenant.enums.RequestStatus;
import com.realestate.leasetenant.model.TenantRequest;
import com.realestate.leasetenant.repository.TenantRequestRepository;

@Service
public class TenantRequestService {

    private final TenantRequestRepository repo;

    public TenantRequestService(TenantRequestRepository repo) {
        this.repo = repo;
    }

    public void save(TenantRequest request) {
        request.setStatus(RequestStatus.PENDING);
        repo.save(request);
    }
}