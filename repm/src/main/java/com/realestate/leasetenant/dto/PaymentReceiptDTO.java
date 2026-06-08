package com.realestate.leasetenant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentReceiptDTO {

    private String tenantFullName;
    private String tenantEmail;
    private String invoiceRef;
    private String leaseRef;
    private BigDecimal amountPaid;
    private String transactionRef;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private String invoiceStatus;
    private String unitNumber;
    private String propertyName;

    // ✅ Constructor
    public PaymentReceiptDTO() {}

    // ✅ Getters & Setters
    public String getTenantFullName() { return tenantFullName; }
    public void setTenantFullName(String tenantFullName) {
        this.tenantFullName = tenantFullName;
    }

    public String getTenantEmail() { return tenantEmail; }
    public void setTenantEmail(String tenantEmail) {
        this.tenantEmail = tenantEmail;
    }

    public String getInvoiceRef() { return invoiceRef; }
    public void setInvoiceRef(String invoiceRef) {
        this.invoiceRef = invoiceRef;
    }

    public String getLeaseRef() { return leaseRef; }
    public void setLeaseRef(String leaseRef) {
        this.leaseRef = leaseRef;
    }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getInvoiceStatus() { return invoiceStatus; }
    public void setInvoiceStatus(String invoiceStatus) {
    	this.invoiceStatus = invoiceStatus;
    }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) {
        this.unitNumber = unitNumber;
    }

    public String getPropertyName() { return propertyName; }
    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }
}
 