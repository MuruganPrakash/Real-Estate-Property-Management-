package com.realestate.leasetenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class TenantRequestDTO {

    @NotBlank(message = "First name configuration profile assignment is required")
    private String firstName;

    @NotBlank(message = "Last name configuration profile assignment is required")
    private String lastName;

    @NotBlank(message = "Target email assignment coordinate is required")
    @Email(message = "Invalid incoming format standard identified")
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
        message = "Unsupported custom organizational domain structure rule"
    )
    private String email;

    @NotBlank(message = "Contact phone tracking coordinate parameters required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone tracking string must consist of exactly 10 raw digits")
    private String phone;

    // Getters & Setters
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}