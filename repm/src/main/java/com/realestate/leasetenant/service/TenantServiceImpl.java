package com.realestate.leasetenant.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.realestate.leasetenant.enums.TenantStatus;
import com.realestate.leasetenant.exception.TenantNotFoundException;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.repository.TenantRepository;

@Service
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;

    public TenantServiceImpl(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    public Tenant addTenant(Tenant tenant) {
        String email = tenant.getEmail().toLowerCase().trim();

        if (tenantRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        if (!(email.endsWith("@gmail.com") ||
              email.endsWith("@yahoo.com") ||
              email.endsWith("@outlook.com") ||
              email.endsWith("@skcet.ac.in"))) { // Added organizational compliance mapping
            throw new RuntimeException("Unsupported email domain");
        }

        tenant.setEmail(email);
        tenant.setStatus(TenantStatus.INACTIVE);
        tenant.setCurrentUnitId(null);

        return tenantRepository.save(tenant);
    }

    @Override
    public Tenant updateTenant(Integer tenantId, Tenant tenant) {
        Tenant existingTenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found with id: " + tenantId));

        String email = tenant.getEmail().toLowerCase().trim();

        if (!existingTenant.getEmail().equalsIgnoreCase(email) &&
                tenantRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        if (!(email.endsWith("@gmail.com") ||
              email.endsWith("@yahoo.com") ||
              email.endsWith("@outlook.com") ||
              email.endsWith("@skcet.ac.in"))) {
            throw new RuntimeException("Unsupported email domain");
        }

        existingTenant.setFirstName(tenant.getFirstName());
        existingTenant.setLastName(tenant.getLastName());
        existingTenant.setEmail(email);
        existingTenant.setPhone(tenant.getPhone());

        return tenantRepository.save(existingTenant);
    }

    @Override
    public Tenant getTenantProfile(Integer tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found with id: " + tenantId));
    }

    @Override
    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }

    @Override
    public void deactivateTenant(Integer tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found with id: " + tenantId));

        if (tenant.getCurrentUnitId() != null) {
            throw new RuntimeException("Cannot deactivate tenant with active lease");
        }

        tenant.setStatus(TenantStatus.INACTIVE);
        tenantRepository.save(tenant);
    }
}