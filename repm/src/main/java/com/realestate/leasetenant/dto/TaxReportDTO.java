package com.realestate.leasetenant.dto;

import java.math.BigDecimal;

public class TaxReportDTO {

    private Integer ownerId;
    private BigDecimal grossRent;
    private BigDecimal expenses;
    private BigDecimal netPayout;

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
    }

    public BigDecimal getGrossRent() {
        return grossRent;
    }

    public void setGrossRent(BigDecimal grossRent) {
        this.grossRent = grossRent;
    }

    public BigDecimal getExpenses() {
        return expenses;
    }

    public void setExpenses(BigDecimal expenses) {
        this.expenses = expenses;
    }

    public BigDecimal getNetPayout() {
        return netPayout;
    }

    public void setNetPayout(BigDecimal netPayout) {
        this.netPayout = netPayout;
    }
}
