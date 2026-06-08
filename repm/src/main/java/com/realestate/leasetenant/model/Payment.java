package com.realestate.leasetenant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.realestate.leasetenant.enums.PaymentMethod;
import jakarta.persistence.*;

@Entity
@Table(name = "Payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer paymentId;          // INT

    @ManyToOne
    @JoinColumn(name = "invoiceId")
    private Invoice invoice;             // FK → INT

    @ManyToOne
    @JoinColumn(name = "tenantId")
    private Tenant tenant;               // FK → INT

    @Column(name = "paymentDate")
    private LocalDateTime paymentDate;   // DATETIME

    @Column(name = "amount", precision = 15, scale = 2)
    private BigDecimal amount;            // DECIMAL(15,2)

    @Enumerated(EnumType.STRING)
    @Column(name = "paymentMethod")
    private PaymentMethod paymentMethod; // ENUM

    @Column(name = "transactionRef", length = 200)
    private String transactionRef;       // VARCHAR(200)

    // ===== Getters & Setters =====

    public Integer getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }
}