package com.realestate.leasetenant.dto;


public class UnitResponseDTO {

    private Integer id;

    private String unitNumber;

    private Integer bedrooms;

    private Integer bathrooms;

    private Double rentAmount;

    private Integer squareFeet;

    private String availabilityStatus;

    // GETTERS AND SETTERS

    public Integer getId() {

        return id;

    }

    public void setId(Integer id) {
        this.id = id;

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

}
