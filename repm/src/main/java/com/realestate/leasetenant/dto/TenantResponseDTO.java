package com.realestate.leasetenant.dto;

import com.realestate.leasetenant.enums.TenantStatus;

public class TenantResponseDTO {

    private Integer tenantId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private TenantStatus status;

    // Getters & Setters
    public Integer getTenantId() { return tenantId; }
    public void setTenantId(Integer tenantId) { this.tenantId = tenantId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
}