package com.realestate.leasetenant.repository;

import com.realestate.leasetenant.model.LeaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaseRequestRepository extends JpaRepository<LeaseRequest, Integer> {
    List<LeaseRequest> findByTenantId(Integer tenantId);
}
