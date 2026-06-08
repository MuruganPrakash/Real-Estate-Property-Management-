package com.realestate.leasetenant.model;

import jakarta.persistence.*;

@Entity
@Table(name = "technician")
public class Technician {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "technician_id")
    private Integer technicianId;
 
    @Column(name = "name")
    private String name;

    @Column(name = "email", unique = true, nullable = false) // ✅ ADDED COLUMN
    private String email;
 
    @Column(name = "specialty")
    private String specialty;
 
    @Column(name = "phone_number")
    private String phoneNumber;
 
    @Column(name = "is_available")
    private Boolean isAvailable = true;
 
    public Technician() {
    }
 
    public Integer getTechnicianId() { return technicianId; }
    public void setTechnicianId(Integer technicianId) { this.technicianId = technicianId; }
 
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; } // ✅ ADDED GETTER
    public void setEmail(String email) { this.email = email; } // ✅ ADDED SETTER
 
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
 
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
 
    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
}