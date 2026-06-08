package com.realestate.leasetenant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.realestate.leasetenant.model.TenantRequest;

public interface TenantRequestRepository extends JpaRepository<TenantRequest, Integer> {
    // Standard CRUD abstractions mapped perfectly
}