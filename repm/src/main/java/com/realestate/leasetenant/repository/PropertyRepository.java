package com.realestate.leasetenant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.realestate.leasetenant.model.Property;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Integer> {
    // Basic CRUD framework
}