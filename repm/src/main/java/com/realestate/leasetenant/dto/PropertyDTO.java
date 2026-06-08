package com.realestate.leasetenant.dto;


import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PropertyDTO {
    @NotBlank(message = "Property name is required")
    @Size(min = 3, message = "Property name must contain minimum 3 characters")
    private String name;
    @NotBlank(message = "Address is required")
    @Size(min = 5, message = "Address must contain minimum 5 characters")
    private String address;
    @NotBlank(message = "City is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "City should contain only alphabets")
    private String city;
    @NotBlank(message = "State is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "State should contain only alphabets")
    private String state;
    @NotBlank(message = "ZipCode is required")
    @Pattern(regexp = "\\d{6}", message = "ZipCode must contain exactly 6 digits")
    private String zipCode;
    @NotNull(message = "Owner ID is required")
    @Min(value = 1, message = "Owner ID must be greater than 0")
    private Integer ownerId;
    @NotBlank(message = "Status is required")
    private String status;
    // ✅ Image path set by controller after saving uploaded file to disk
    private String imagePath;
    // IMPORTANT
    @Valid
    private List<UnitDTO> units;

    // GETTERS AND SETTERS
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public List<UnitDTO> getUnits() {
        return units;
    }

    public void setUnits(List<UnitDTO> units) {
        this.units = units;
    }
}