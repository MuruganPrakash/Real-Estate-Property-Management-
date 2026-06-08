package com.realestate.leasetenant.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.realestate.leasetenant.enums.LeaseStatus;
import com.realestate.leasetenant.model.Lease;

public interface LeaseRepository extends JpaRepository<Lease, Integer> {

    Optional<Lease> findByTenantIdAndLeaseStatus(Integer tenantId, LeaseStatus leaseStatus);

    Optional<Lease> findByUnitIdAndLeaseStatus(Integer unitId, LeaseStatus leaseStatus);

    List<Lease> findByTenantId(Integer tenantId);
}