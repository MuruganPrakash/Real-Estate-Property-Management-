package com.realestate.leasetenant.model;

import com.realestate.leasetenant.enums.LeaseStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "Lease")
public class Lease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leaseId")
    private Integer leaseId;

    @NotNull
    @Column(name = "unitId", nullable = false)
    private Integer unitId;

    @NotNull
    @Column(name = "tenantId", nullable = false)
    private Integer tenantId;

    @NotNull
    @Column(name = "startDate", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Future
    @Column(name = "endDate", nullable = false)
    private LocalDate endDate;

    @NotNull
    @Positive
    @Column(name = "monthlyRent", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyRent;

    @PositiveOrZero
    @Column(name = "securityDeposit", precision = 15, scale = 2)
    private BigDecimal securityDeposit;

    @Enumerated(EnumType.STRING)
    @Column(name = "leaseStatus", nullable = false)
    private LeaseStatus leaseStatus;

    public Lease() {}

    // Getters & Setters
    public Integer getLeaseId() { return leaseId; }
    public void setLeaseId(Integer leaseId) { this.leaseId = leaseId; }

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

    public LeaseStatus getLeaseStatus() { return leaseStatus; }
    public void setLeaseStatus(LeaseStatus leaseStatus) { this.leaseStatus = leaseStatus; }
}