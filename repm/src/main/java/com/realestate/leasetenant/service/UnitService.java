package com.realestate.leasetenant.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.leasetenant.dto.UnitDTO;
import com.realestate.leasetenant.dto.UnitResponseDTO;
import com.realestate.leasetenant.enums.AvailabilityStatus;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.repository.UnitRepository;
import com.realestate.leasetenant.repository.PropertyRepository;

@Service
public class UnitService {

    private final UnitRepository repo;
    private final PropertyRepository propertyRepo;

    public UnitService(UnitRepository repo, PropertyRepository propertyRepo) {
        this.repo = repo;
        this.propertyRepo = propertyRepo;
    }

    // ✅ SAVE FRESH SPACE UNIT OPERATIONAL PIPELINE
    @Transactional
    public UnitResponseDTO saveUnit(UnitDTO dto) {
        Property property = propertyRepo.findById(dto.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property Not Found"));

        Unit unit = new Unit();
        unit.setUnitNumber(dto.getUnitNumber());
        unit.setBedrooms(dto.getBedrooms());
        unit.setBathrooms(BigDecimal.valueOf(dto.getBathrooms()).setScale(1));
        unit.setMonthlyRent(BigDecimal.valueOf(dto.getRentAmount()));
        unit.setSquareFeet(dto.getSquareFeet());
        unit.setProperty(property);

        // ✅ Set image paths if provided by controller after file upload
        if (dto.getImage1() != null) unit.setImage1(dto.getImage1());
        if (dto.getImage2() != null) unit.setImage2(dto.getImage2());
        if (dto.getImage3() != null) unit.setImage3(dto.getImage3());

        try {
            unit.setAvailabilityStatus(
                    AvailabilityStatus.valueOf(dto.getAvailabilityStatus().toUpperCase()));
        } catch (Exception e) {
            unit.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        }

        Unit savedUnit = repo.save(unit);

        UnitResponseDTO response = new UnitResponseDTO();
        response.setId(savedUnit.getUnitId());
        response.setUnitNumber(savedUnit.getUnitNumber());
        response.setBedrooms(savedUnit.getBedrooms());
        response.setBathrooms(savedUnit.getBathrooms().intValue());
        response.setRentAmount(savedUnit.getMonthlyRent().doubleValue());
        response.setSquareFeet(savedUnit.getSquareFeet());
        response.setAvailabilityStatus(savedUnit.getAvailabilityStatus().name());

        return response;
    }

    // ✅ READ ALL MONITORED UNITS
    @Transactional(readOnly = true)
    public List<Unit> getAllUnits() {
        return repo.findAll();
    }

    // ✅ COMMIT AND UPDATE SPECIFICATIONS MODIFICATIONS PIPELINE
    @Transactional
    public void updateUnitSpecifications(int id, UnitDTO dto) {
        Unit unit = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Space unit record matching index #" + id + " does not exist."));

        if (dto.getUnitNumber() != null) {
            unit.setUnitNumber(dto.getUnitNumber());
        }
        if (dto.getSquareFeet() != null) {
            unit.setSquareFeet(dto.getSquareFeet());
        }
        if (dto.getBedrooms() != null) {
            unit.setBedrooms(dto.getBedrooms());
        }
        if (dto.getBathrooms() != null) {
            unit.setBathrooms(BigDecimal.valueOf(dto.getBathrooms()).setScale(1));
        }
        if (dto.getRentAmount() != null) {
            unit.setMonthlyRent(BigDecimal.valueOf(dto.getRentAmount()));
        }
        if (dto.getAvailabilityStatus() != null) {
            try {
                unit.setAvailabilityStatus(AvailabilityStatus.valueOf(dto.getAvailabilityStatus().toUpperCase()));
            } catch (Exception e) {
                // Keep original fallback configuration state if parsing drops
            }
        }

        // ✅ Only overwrite image if a new path was provided (non-null, non-blank)
        if (dto.getImage1() != null && !dto.getImage1().isBlank()) unit.setImage1(dto.getImage1());
        if (dto.getImage2() != null && !dto.getImage2().isBlank()) unit.setImage2(dto.getImage2());
        if (dto.getImage3() != null && !dto.getImage3().isBlank()) unit.setImage3(dto.getImage3());

        repo.save(unit);
        System.out.println("🎯 Unit specifications successfully committed for ID #" + id);
    }
}