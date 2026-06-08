package com.realestate.leasetenant.dto;

import com.realestate.leasetenant.enums.PaymentMethod;
import java.math.BigDecimal;

public class PaymentRequestDTO {

    private Long invoiceId;
    private Long tenantId;
    private BigDecimal amount;
    private String paymentToken;      // token from Stripe.js
    private PaymentMethod paymentMethod;

    // Default Constructor
    public PaymentRequestDTO() {}

    // ✅ Getters & Setters
    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentToken() { return paymentToken; }
    public void setPaymentToken(String paymentToken) { this.paymentToken = paymentToken; }

    // Smart Getter: If paymentMethod is null, it defaults to CARD to pass validation
    public PaymentMethod getPaymentMethod() { 
        if (this.paymentMethod == null) {
            return PaymentMethod.CARD; 
        }
        return paymentMethod; 
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}

