package com.realestate.leasetenant.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class LeaseRenewDTO {

    @NotNull(message = "New extension boundary date is required")
    @Future(message = "Extension coordinate must point to a future timeline target")
    private LocalDate newEndDate;

    @NotNull(message = "Revised baseline rent parameters are required")
    @Positive(message = "Revised rental parameters must be positive value configurations")
    private BigDecimal revisedRent;

    // Getters & Setters
    public LocalDate getNewEndDate() { return newEndDate; }
    public void setNewEndDate(LocalDate newEndDate) { this.newEndDate = newEndDate; }

    public BigDecimal getRevisedRent() { return revisedRent; }
    public void setRevisedRent(BigDecimal revisedRent) { this.revisedRent = revisedRent; }
}