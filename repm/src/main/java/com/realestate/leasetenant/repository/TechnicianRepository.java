package com.realestate.leasetenant.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.realestate.leasetenant.model.Technician;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Integer>{
 
}