package com.realestate.leasetenant.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.realestate.leasetenant.enums.RequestStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "LeaseRequest")
public class LeaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer leaseRequestId;

    @Column(nullable = false)
    private Integer tenantId;

    @Column(nullable = false)
    private Integer unitId;

    private Integer propertyId;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(length = 300)
    private String tenantSignature;

    @Column(nullable = false)
    private Boolean termsAccepted = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;

    private LocalDateTime submittedOn = LocalDateTime.now();

    // Getters & Setters
    public Integer getLeaseRequestId() { return leaseRequestId; }
    public void setLeaseRequestId(Integer leaseRequestId) { this.leaseRequestId = leaseRequestId; }

    public Integer getTenantId() { return tenantId; }
    public void setTenantId(Integer tenantId) { this.tenantId = tenantId; }

    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public Integer getPropertyId() { return propertyId; }
    public void setPropertyId(Integer propertyId) { this.propertyId = propertyId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getTenantSignature() { return tenantSignature; }
    public void setTenantSignature(String tenantSignature) { this.tenantSignature = tenantSignature; }

    public Boolean getTermsAccepted() { return termsAccepted; }
    public void setTermsAccepted(Boolean termsAccepted) { this.termsAccepted = termsAccepted; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public LocalDateTime getSubmittedOn() { return submittedOn; }
    public void setSubmittedOn(LocalDateTime submittedOn) { this.submittedOn = submittedOn; }
}
