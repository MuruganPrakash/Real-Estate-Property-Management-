package com.realestate.leasetenant.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.leasetenant.dto.PropertyDTO;
import com.realestate.leasetenant.dto.UpdatePropertyDTO;
import com.realestate.leasetenant.dto.PropertyResponseDTO;
import com.realestate.leasetenant.enums.AvailabilityStatus;
import com.realestate.leasetenant.enums.PropertyStatus;
import com.realestate.leasetenant.exception.PropertyNotFoundException;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.repository.PropertyRepository;

@Service
public class PropertyService {

    private final PropertyRepository repo;

    public PropertyService(PropertyRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Property> getAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Property getById(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new PropertyNotFoundException("Property Not Found"));
    }

    @Transactional
    public PropertyResponseDTO save(PropertyDTO dto) {
        Property property = new Property();
        property.setName(dto.getName());
        property.setAddress(dto.getAddress());
        property.setCity(dto.getCity());
        property.setState(dto.getState());
        property.setZipCode(dto.getZipCode());
        property.setOwnerId(dto.getOwnerId());
        if (dto.getImagePath() != null) property.setImagePath(dto.getImagePath());

        if (dto.getStatus() != null) {
            try {
                property.setStatus(PropertyStatus.valueOf(dto.getStatus().toUpperCase()));
            } catch (Exception e) {
                property.setStatus(PropertyStatus.ACTIVE);
            }
        } else {
            property.setStatus(PropertyStatus.ACTIVE);
        }

        if (dto.getUnits() != null) {
            List<Unit> units = dto.getUnits().stream().map(unitDto -> {
                Unit unit = new Unit();
                unit.setUnitNumber(unitDto.getUnitNumber());
                unit.setBedrooms(unitDto.getBedrooms());
                unit.setBathrooms(BigDecimal.valueOf(unitDto.getBathrooms()).setScale(1));
                unit.setSquareFeet(unitDto.getSquareFeet());
                unit.setMonthlyRent(BigDecimal.valueOf(unitDto.getRentAmount()));

                try {
                    unit.setAvailabilityStatus(AvailabilityStatus.valueOf(unitDto.getAvailabilityStatus().toUpperCase()));
                } catch (Exception e) {
                    unit.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
                }

                unit.setProperty(property);
                return unit;
            }).toList();

            property.setUnits(units);
        }

        Property savedProperty = repo.save(property);

        PropertyResponseDTO response = new PropertyResponseDTO();
        response.setMessage("Property Added Successfully");
        response.setData(savedProperty);
        response.setTime(LocalDateTime.now().toString());
        return response;
    }

    @Transactional
    public PropertyResponseDTO update(int id, UpdatePropertyDTO dto) {
        Property property = repo.findById(id)
                .orElseThrow(() -> new PropertyNotFoundException("Property Not Found"));

        if (dto.getName() != null) property.setName(dto.getName());
        if (dto.getAddress() != null) property.setAddress(dto.getAddress());
        if (dto.getCity() != null) property.setCity(dto.getCity());
        if (dto.getState() != null) property.setState(dto.getState());
        if (dto.getZipCode() != null) property.setZipCode(dto.getZipCode());
        if (dto.getOwnerId() != null) property.setOwnerId(dto.getOwnerId());
        if (dto.getImagePath() != null && !dto.getImagePath().isBlank()) property.setImagePath(dto.getImagePath());

        if (dto.getStatus() != null) {
            try {
                property.setStatus(PropertyStatus.valueOf(dto.getStatus().toUpperCase()));
            } catch (Exception e) {
                // Keep original
            }
        }

        Property updatedProperty = repo.save(property);

        PropertyResponseDTO response = new PropertyResponseDTO();
        response.setMessage("Property Updated Successfully");
        response.setData(updatedProperty);
        response.setTime(LocalDateTime.now().toString());
        return response;
    }

    @Transactional
    public void delete(int id) {
        if (!repo.existsById(id)) {
            throw new PropertyNotFoundException("Property Not Found");
        }
        repo.deleteById(id);
    }
}