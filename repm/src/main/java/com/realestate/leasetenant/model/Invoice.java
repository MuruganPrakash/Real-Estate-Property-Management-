package com.realestate.leasetenant.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.realestate.leasetenant.enums.InvoiceStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "Invoice")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer invoiceId;         // INT

    @ManyToOne
    @JoinColumn(name = "leaseId")
    private Lease lease;               // FK → INT

    @Column(name = "invoiceDate")
    private LocalDate invoiceDate;     // DATE

    @Column(name = "dueDate")
    private LocalDate dueDate;         // DATE

    @Column(name = "amountDue", precision = 15, scale = 2)
    private BigDecimal amountDue;      // DECIMAL(15,2)

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private InvoiceStatus status;      // ENUM

    // ===== Getters & Setters =====

    public Integer getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Integer invoiceId) {
        this.invoiceId = invoiceId;
    }

    public Lease getLease() {
        return lease;
    }

    public void setLease(Lease lease) {
        this.lease = lease;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getAmountDue() {
        return amountDue;
    }

    public void setAmountDue(BigDecimal amountDue) {
        this.amountDue = amountDue;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
}