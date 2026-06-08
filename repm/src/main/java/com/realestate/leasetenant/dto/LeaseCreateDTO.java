package com.realestate.leasetenant.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class LeaseCreateDTO {

    @NotNull(message = "Unit ID selection is required")
    private Integer unitId;

    @NotNull(message = "Tenant ID target mapping is required")
    private Integer tenantId;

    @NotNull(message = "Lease execution start date is required")
    private LocalDate startDate;

    @NotNull(message = "Lease termination end date is required")
    @Future(message = "End date must be a future timeline coordinate")
    private LocalDate endDate;

    @NotNull(message = "Monthly rent allocation parameters are required")
    @Positive(message = "Monthly rent must be a positive numeric assignment value")
    private BigDecimal monthlyRent;

    @Positive(message = "Security deposit must be a positive numeric assignment value")
    private BigDecimal securityDeposit;

    // Getters & Setters
    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public Integer getTenantId() { return tenantId; }
    public void setTenantId(Integer tenantId) { this.tenantId = tenantId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }

    public BigDecimal getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
}