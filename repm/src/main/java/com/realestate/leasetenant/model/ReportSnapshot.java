package com.realestate.leasetenant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ReportSnapshot")
public class ReportSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reportId")
    private Integer reportId;              // INT

    @Column(name = "reportType", length = 100)
    private String reportType;             // VARCHAR(100)

    @Column(name = "generatedOn")
    private LocalDateTime generatedOn;     // DATETIME

    @Column(name = "payloadUrl", length = 500)
    private String payloadUrl;             // VARCHAR(500)

    @Column(name = "generatedBy")
    private Integer generatedBy;           // INT

    // ✅ unchanged lifecycle safety
    @PrePersist
    public void onCreate() {
        if (generatedOn == null) {
            generatedOn = LocalDateTime.now();
        }
    }

    // ===== Getters & Setters =====

    public Integer getReportId() {
        return reportId;
    }

    public void setReportId(Integer reportId) {
        this.reportId = reportId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public LocalDateTime getGeneratedOn() {
        return generatedOn;
    }

    public void setGeneratedOn(LocalDateTime generatedOn) {
        this.generatedOn = generatedOn;
    }

    public String getPayloadUrl() {
        return payloadUrl;
    }

    public void setPayloadUrl(String payloadUrl) {
        this.payloadUrl = payloadUrl;
    }

    public Integer getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(Integer generatedBy) {
        this.generatedBy = generatedBy;
    }
}