package com.realestate.leasetenant.service;

import java.util.List;
import com.realestate.leasetenant.model.Tenant;

public interface TenantService {

    Tenant addTenant(Tenant tenant);

    Tenant updateTenant(Integer tenantId, Tenant tenant);

    Tenant getTenantProfile(Integer tenantId);

    List<Tenant> getAllTenants();

    void deactivateTenant(Integer tenantId);
}