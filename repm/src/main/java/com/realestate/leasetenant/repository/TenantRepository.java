package com.realestate.leasetenant.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.realestate.leasetenant.model.Tenant;

public interface TenantRepository extends JpaRepository<Tenant, Integer> {

    Optional<Tenant> findByEmail(String email);

    Optional<Tenant> findByTenantId(Integer tenantId);

    // ✅ Crucial validation gate used by controllers to prevent duplicate profiles
    boolean existsByEmail(String email);
}