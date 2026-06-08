package com.realestate.leasetenant.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.leasetenant.dto.LeaseCreateDTO;
import com.realestate.leasetenant.dto.LeaseRenewDTO;
import com.realestate.leasetenant.enums.AvailabilityStatus;
import com.realestate.leasetenant.enums.LeaseStatus;
import com.realestate.leasetenant.enums.PropertyStatus;
import com.realestate.leasetenant.enums.TenantStatus;
import com.realestate.leasetenant.exception.LeaseNotFoundException;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.repository.LeaseRepository;
import com.realestate.leasetenant.repository.PropertyRepository;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.UnitRepository;

@Service
@Transactional
public class LeaseServiceImpl implements LeaseService {

    private final LeaseRepository leaseRepository;
    private final UnitRepository unitRepository;
    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;

    public LeaseServiceImpl(
            LeaseRepository leaseRepository,
            UnitRepository unitRepository,
            TenantRepository tenantRepository,
            PropertyRepository propertyRepository) {

        this.leaseRepository = leaseRepository;
        this.unitRepository = unitRepository;
        this.tenantRepository = tenantRepository;
        this.propertyRepository = propertyRepository;
    }

    @Override
    public Lease createLease(LeaseCreateDTO dto) {
        Unit unit = unitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new RuntimeException("Unit not found"));

        if (unit.getAvailabilityStatus() != AvailabilityStatus.AVAILABLE) {
            throw new RuntimeException("Unit is not available");
        }

        Property property = unit.getProperty();
        if (property.getStatus() == PropertyStatus.INACTIVE) {
            throw new RuntimeException("Cannot create lease under inactive property");
        }

        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        if (tenant.getCurrentUnitId() != null) {
            throw new RuntimeException("Tenant already has an active lease");
        }

        Lease lease = new Lease();
        lease.setUnitId(dto.getUnitId());
        lease.setTenantId(dto.getTenantId());
        lease.setStartDate(dto.getStartDate());
        lease.setEndDate(dto.getEndDate());
        lease.setMonthlyRent(dto.getMonthlyRent());
        lease.setSecurityDeposit(dto.getSecurityDeposit());
        lease.setLeaseStatus(LeaseStatus.ACTIVE);

        Lease savedLease = leaseRepository.save(lease);

        unit.setAvailabilityStatus(AvailabilityStatus.OCCUPIED);
        tenant.setCurrentUnitId(unit.getUnitId());
        tenant.setStatus(TenantStatus.ACTIVE);
        property.setStatus(PropertyStatus.ACTIVE);

        return savedLease;
    }

    @Override
    public Lease renewLease(Integer leaseId, LeaseRenewDTO dto) {
        Lease existingLease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new LeaseNotFoundException("Lease not found with id: " + leaseId));

        if (existingLease.getLeaseStatus() != LeaseStatus.ACTIVE) {
            throw new RuntimeException("Only active leases can be renewed");
        }

        existingLease.setEndDate(dto.getNewEndDate());
        existingLease.setMonthlyRent(dto.getRevisedRent());

        return leaseRepository.save(existingLease);
    }

    @Override
    public Lease terminateLease(Integer leaseId) {
        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() -> new LeaseNotFoundException("Lease not found with id: " + leaseId));

        if (lease.getLeaseStatus() != LeaseStatus.ACTIVE) {
            throw new RuntimeException("Only active leases can be terminated");
        }

        lease.setLeaseStatus(LeaseStatus.TERMINATED);

        Unit unit = unitRepository.findById(lease.getUnitId())
                .orElseThrow(() -> new RuntimeException("Unit not found"));
        unit.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);

        Tenant tenant = tenantRepository.findById(lease.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        tenant.setCurrentUnitId(null);
        tenant.setStatus(TenantStatus.INACTIVE);

        updatePropertyStatus(unit.getProperty().getPropertyId());

        return lease;
    }

    @Override
    public Lease getLeaseDetails(Integer leaseId) {
        return leaseRepository.findById(leaseId)
                .orElseThrow(() -> new LeaseNotFoundException("Lease not found with id: " + leaseId));
    }

    @Override
    public List<Lease> getAllLeases() {
        return leaseRepository.findAll();
    }

    private void updatePropertyStatus(Integer propertyId) {
        long activeLeaseCount = leaseRepository.findAll().stream()
                .filter(l -> l.getLeaseStatus() == LeaseStatus.ACTIVE)
                .filter(l -> {
                    Unit u = unitRepository.findById(l.getUnitId()).orElse(null);
                    return u != null && u.getProperty().getPropertyId().equals(propertyId);
                })
                .count();

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (activeLeaseCount == 0) {
            property.setStatus(PropertyStatus.INACTIVE);
        } else {
            property.setStatus(PropertyStatus.ACTIVE);
        }
    }
}