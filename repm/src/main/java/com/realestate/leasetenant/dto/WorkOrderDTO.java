package com.realestate.leasetenant.dto;
import jakarta.validation.constraints.*;

public class WorkOrderDTO {
    @NotNull(message = "Unit ID is mandatory")
    private Long unitId;
 
    private Long tenantId;
 
    @NotBlank(message = "Description cannot be blank")
    @Size(min = 10, message = "Description should be at least 10 characters")
    private String description;
 
    @NotBlank(message = "Priority is required")
    private String priority;
 
    
    public Long getUnitId() { return unitId; }
    public Long getTenantId() { return tenantId; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
 
    
    public void setUnitId(Long unitId) { this.unitId = unitId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
}
