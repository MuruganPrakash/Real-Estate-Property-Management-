package com.realestate.leasetenant.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.realestate.leasetenant.enums.AvailabilityStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Unit")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer unitId;

    @NotBlank(message = "Unit number is required")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Unit number should be alphanumeric")
    @Column(nullable = false, length = 50)
    private String unitNumber;

    @NotNull(message = "Bedrooms value is required")
    @Min(value = 0, message = "Bedrooms cannot be negative")
    @Column(nullable = false)
    private Integer bedrooms;

    @NotNull(message = "Bathrooms value is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Bathrooms cannot be negative")
    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal bathrooms;

    @NotNull(message = "Square feet is required")
    @Min(value = 100, message = "Square feet must be greater than 100")
    @Column(nullable = false)
    private Integer squareFeet;

    @NotNull(message = "Rent amount is required")
    @DecimalMin(value = "1000.00", inclusive = true, message = "Rent amount must be greater than 1000")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyRent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.AVAILABLE;

    // ✅ Unit gallery images — up to 3, paths stored as strings
    @Column(length = 500)
    private String image1;

    @Column(length = 500)
    private String image2;

    @Column(length = 500)
    private String image3;

    @NotNull(message = "Property reference relation is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propertyId", nullable = false)
    @JsonBackReference
    private Property property;

    // ===== Getters & Setters =====
    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }

    public BigDecimal getBathrooms() { return bathrooms; }
    public void setBathrooms(BigDecimal bathrooms) { this.bathrooms = bathrooms; }

    public Integer getSquareFeet() { return squareFeet; }
    public void setSquareFeet(Integer squareFeet) { this.squareFeet = squareFeet; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }

    public AvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public String getImage1() { return image1; }
    public void setImage1(String image1) { this.image1 = image1; }

    public String getImage2() { return image2; }
    public void setImage2(String image2) { this.image2 = image2; }

    public String getImage3() { return image3; }
    public void setImage3(String image3) { this.image3 = image3; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }
}