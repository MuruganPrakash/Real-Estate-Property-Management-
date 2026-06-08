package com.realestate.leasetenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class UnitDTO {

    // ✅ FIX ADDED
    @NotNull(message = "Property ID is required")
    @Min(value = 1, message = "Property ID must be valid")
    private Integer propertyId;

    @NotBlank(message = "Unit number is required")
    @Pattern(
        regexp = "^[A-Za-z0-9]+$",
        message = "Unit number should be alphanumeric"
    )
    private String unitNumber;

    @NotNull(message = "Bedrooms value is required")
    @Min(value = 1, message = "Bedrooms must be greater than 0")
    private Integer bedrooms;

    @NotNull(message = "Bathrooms value is required")
    @Min(value = 1, message = "Bathrooms must be greater than 0")
    private Integer bathrooms;

    @NotNull(message = "Rent amount is required")
    @Min(value = 1000, message = "Rent amount must be greater than 1000")
    private Double rentAmount;

    @NotNull(message = "Square feet is required")
    @Min(value = 100, message = "Square feet must be greater than 100")
    private Integer squareFeet;

    @NotBlank(message = "Availability status is required")
    private String availabilityStatus;

    // ✅ Unit image paths — set by controller after uploading files to disk
    private String image1;
    private String image2;
    private String image3;

    // ✅ GETTERS & SETTERS

    public Integer getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Integer propertyId) {
        this.propertyId = propertyId;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public void setUnitNumber(String unitNumber) {
        this.unitNumber = unitNumber;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(Integer bathrooms) {
        this.bathrooms = bathrooms;
    }

    public Double getRentAmount() {
        return rentAmount;
    }

    public void setRentAmount(Double rentAmount) {
        this.rentAmount = rentAmount;
    }

    public Integer getSquareFeet() {
        return squareFeet;
    }

    public void setSquareFeet(Integer squareFeet) {
        this.squareFeet = squareFeet;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getImage1() { return image1; }
    public void setImage1(String image1) { this.image1 = image1; }

    public String getImage2() { return image2; }
    public void setImage2(String image2) { this.image2 = image2; }

    public String getImage3() { return image3; }
    public void setImage3(String image3) { this.image3 = image3; }
}
