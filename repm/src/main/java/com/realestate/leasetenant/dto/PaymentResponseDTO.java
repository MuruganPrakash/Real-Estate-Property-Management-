package com.realestate.leasetenant.dto;

import com.realestate.leasetenant.enums.InvoiceStatus;

public class PaymentResponseDTO {

    private String transactionRef;
    private InvoiceStatus updatedInvoiceStatus;
    private String message;

    public PaymentResponseDTO(String transactionRef,
                               InvoiceStatus updatedInvoiceStatus,
                               String message) {
        this.transactionRef = transactionRef;
        this.updatedInvoiceStatus = updatedInvoiceStatus;
        this.message = message;
    }

    // ✅ Getters & Setters
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }

    public InvoiceStatus getUpdatedInvoiceStatus() { return updatedInvoiceStatus; }
    public void setUpdatedInvoiceStatus(InvoiceStatus updatedInvoiceStatus) {
        this.updatedInvoiceStatus = updatedInvoiceStatus;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
