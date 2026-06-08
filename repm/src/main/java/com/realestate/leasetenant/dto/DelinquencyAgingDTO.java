package com.realestate.leasetenant.dto;

import java.math.BigDecimal;

public class DelinquencyAgingDTO {

    private String tenantName;
    private BigDecimal amountDue;
    private int daysOverdue;

    // ✅ Prevent negative aging bug
    public int getSafeDaysOverdue() {
        return Math.max(daysOverdue, 0);
    }

	public String getTenantName() {
		return tenantName;
	}

	public void setTenantName(String tenantName) {
		this.tenantName = tenantName;
	}

	public BigDecimal getAmountDue() {
		return amountDue;
	}

	public void setAmountDue(BigDecimal amountDue) {
		this.amountDue = amountDue;
	}

	public int getDaysOverdue() {
		return daysOverdue;
	}

	public void setDaysOverdue(int daysOverdue) {
		this.daysOverdue = daysOverdue;
	}

    // Getters & Setters
}