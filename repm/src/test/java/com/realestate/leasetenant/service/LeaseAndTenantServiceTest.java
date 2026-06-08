package com.realestate.leasetenant.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.realestate.leasetenant.dto.LeaseCreateDTO;
import com.realestate.leasetenant.enums.AvailabilityStatus;
import com.realestate.leasetenant.enums.PropertyStatus;
import com.realestate.leasetenant.enums.TenantStatus;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.repository.LeaseRepository;
import com.realestate.leasetenant.repository.PropertyRepository;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.UnitRepository;

@ExtendWith(MockitoExtension.class)
class LeaseAndTenantServiceTest {

    @Mock
    private LeaseRepository leaseRepository;
    @Mock
    private UnitRepository unitRepository;
    @Mock
    private TenantRepository tenantRepository;
    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private LeaseServiceImpl leaseService;

    @InjectMocks
    private TenantServiceImpl tenantService;

    @Test
    void testCreateLease_Success() {
        Property property = new Property();
        property.setPropertyId(10);
        property.setStatus(PropertyStatus.ACTIVE);

        Unit unit = new Unit();
        unit.setUnitId(1);
        unit.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
        unit.setProperty(property);

        Tenant tenant = new Tenant();
        tenant.setTenantId(1);
        tenant.setStatus(TenantStatus.INACTIVE);
        tenant.setCurrentUnitId(null);

        LeaseCreateDTO dto = new LeaseCreateDTO();
        dto.setUnitId(1);
        dto.setTenantId(1);
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusMonths(12));
        dto.setMonthlyRent(BigDecimal.valueOf(1500));
        dto.setSecurityDeposit(BigDecimal.valueOf(3000));

        when(unitRepository.findById(1)).thenReturn(Optional.of(unit));
        when(tenantRepository.findById(1)).thenReturn(Optional.of(tenant));
        when(leaseRepository.save(any(Lease.class))).thenAnswer(i -> i.getArgument(0));

        Lease lease = leaseService.createLease(dto);

        assertNotNull(lease);
        assertEquals(1, lease.getUnitId());
        assertEquals(1, lease.getTenantId());
        verify(leaseRepository, times(1)).save(any(Lease.class));
    }

    @Test
    void testCreateLease_UnitNotAvailable_ThrowsException() {
        Unit unit = new Unit();
        unit.setUnitId(1);
        unit.setAvailabilityStatus(AvailabilityStatus.OCCUPIED);

        LeaseCreateDTO dto = new LeaseCreateDTO();
        dto.setUnitId(1);
        dto.setTenantId(1);
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusMonths(6));
        dto.setMonthlyRent(BigDecimal.valueOf(1000));

        when(unitRepository.findById(1)).thenReturn(Optional.of(unit));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> leaseService.createLease(dto));
        assertEquals("Unit is not available", ex.getMessage());
    }

    @Test
    void testAddTenant_Success() {
        Tenant tenant = new Tenant();
        tenant.setFirstName("John");
        tenant.setLastName("Doe");
        tenant.setEmail("john.doe@gmail.com");

        when(tenantRepository.findByEmail("john.doe@gmail.com")).thenReturn(Optional.empty());
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(i -> i.getArgument(0));

        Tenant saved = tenantService.addTenant(tenant);

        assertNotNull(saved);
        assertEquals("john.doe@gmail.com", saved.getEmail());
        assertEquals(TenantStatus.INACTIVE, saved.getStatus());
        assertNull(saved.getCurrentUnitId());
        verify(tenantRepository, times(1)).save(any(Tenant.class));
    }
}
