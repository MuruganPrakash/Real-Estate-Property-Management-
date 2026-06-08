package com.realestate.leasetenant.model;

import jakarta.persistence.*;

@Entity
@Table(name = "UserCredential")
public class UserCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer credentialId;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // ✅ UPDATED ROLE COMMENT
    // Allowed values:
    // ROLE_PROPERTY_MANAGER
    // ROLE_LEASE_AGENT
    // ROLE_TENANT
    @Column(nullable = false)
    private String role;

    // Nullable for tenant users only
    private Integer tenantId;

    private boolean isActive = true;

    private boolean isTemporaryPassword = false;

    // ✅ GETTERS & SETTERS

    public Integer getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(Integer credentialId) {
        this.credentialId = credentialId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getTenantId() {
        return tenantId;
    }

    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public boolean isTemporaryPassword() {
        return isTemporaryPassword;
    }

    public void setTemporaryPassword(boolean temporaryPassword) {
        this.isTemporaryPassword = temporaryPassword;
    }
}
