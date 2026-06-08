package com.realestate.leasetenant.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.realestate.leasetenant.model.Unit;

@Repository
public interface UnitRepository extends JpaRepository<Unit, Integer> {

    @Query("SELECT u FROM Unit u LEFT JOIN FETCH u.property WHERE u.unitId = :unitId")
    Optional<Unit> findByIdWithProperty(@Param("unitId") int unitId);
}