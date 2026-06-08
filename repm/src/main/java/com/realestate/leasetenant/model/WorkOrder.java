package com.realestate.leasetenant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "workorder")
public class WorkOrder {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "workOrderId") 
    private Long workOrderId;
 
    @Column(name = "unitId") 
    private Long unitId;
 
    @Column(name = "tenantId") 
    private Long tenantId;
    @Column(name = "reportedOn") 
    private LocalDateTime reportedOn = LocalDateTime.now();
    private String description;
 
    @Enumerated(EnumType.STRING)
    private Priority priority;
 
    @Column(name = "assignedTechnicianId") 
    private Integer assignedTechnicianId;
 
    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;
 
    @Column(name = "resolutionNotes") 
    private String resolutionNotes;
 
    public enum Priority { LOW, MEDIUM, HIGH }
    public enum Status { OPEN, IN_PROGRESS, COMPLETED, CANCELLED }
 
    public Long getWorkOrderId() {
		return workOrderId;
	}
	public void setWorkOrderId(Long workOrderId) {
		this.workOrderId = workOrderId;
	}
	public Long getUnitId() {
		return unitId;
	}
	public void setUnitId(Long unitId) {
		this.unitId = unitId;
	}
	public Long getTenantId() {
		return tenantId;
	}
	public void setTenantId(Long tenantId) {
		this.tenantId = tenantId;
	}
	public LocalDateTime getReportedOn() {
		return reportedOn;
	}
	public void setReportedOn(LocalDateTime reportedOn) {
		this.reportedOn = reportedOn;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Priority getPriority() {
		return priority;
	}
	public void setPriority(Priority priority) {
		this.priority = priority;
	}
	public Integer getAssignedTechnicianId() {
		return assignedTechnicianId;
	}
	public void setAssignedTechnicianId(Integer assignedTechnicianId) {
		this.assignedTechnicianId = assignedTechnicianId;
	}
	public Status getStatus() {
		return status;
	}
	public void setStatus(Status status) {
		this.status = status;
	}
	public String getResolutionNotes() {
		return resolutionNotes;
	}
	public void setResolutionNotes(String resolutionNotes) {
		this.resolutionNotes = resolutionNotes;
	}
}