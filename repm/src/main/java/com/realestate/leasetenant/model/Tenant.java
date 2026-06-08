package com.realestate.leasetenant.model;

import com.realestate.leasetenant.enums.TenantStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "Tenant")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tenantId")
    private Integer tenantId;

    @NotBlank(message = "First name is required")
    @Column(name = "firstName", length = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(name = "lastName", length = 100)
    private String lastName;

    @Email(message = "Invalid email format")
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
        message = "Invalid email domain"
    )
    @NotBlank(message = "Email is required")
    @Column(name = "email", unique = true, length = 150)
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "currentUnitId")
    private Integer currentUnitId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TenantStatus status = TenantStatus.INACTIVE;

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

    public Integer getCurrentUnitId() { return currentUnitId; }
    public void setCurrentUnitId(Integer currentUnitId) { this.currentUnitId = currentUnitId; }

    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
}