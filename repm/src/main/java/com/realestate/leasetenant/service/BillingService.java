//package com.realestate.leasetenant.service;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.realestate.leasetenant.enums.InvoiceStatus;
//import com.realestate.leasetenant.enums.PaymentMethod;
//import com.realestate.leasetenant.model.Invoice;
//import com.realestate.leasetenant.model.Lease;
//import com.realestate.leasetenant.model.Payment;
//import com.realestate.leasetenant.model.Tenant;
//import com.realestate.leasetenant.repository.InvoiceRepository;
//import com.realestate.leasetenant.repository.PaymentRepository;
//
//@Service
//public class BillingService {
//    @Autowired
//    private InvoiceRepository invoiceRepo;
//    @Autowired
//    private PaymentRepository paymentRepo;
//
//    public Invoice generateRentInvoice(Lease lease, BigDecimal amount) {
//        Invoice invoice = new Invoice();
//        invoice.setLease(lease);
//        invoice.setInvoiceDate(LocalDate.now());
//        invoice.setDueDate(LocalDate.now().plusDays(5));
//        invoice.setAmountDue(amount);
//        invoice.setStatus(InvoiceStatus.UNPAID);
//        return invoiceRepo.save(invoice);
//    }
//
//    public Payment recordPayment(Integer invoiceId, Integer tenantId, BigDecimal amount, PaymentMethod method) {
//        Payment payment = new Payment();
//        payment.setInvoice(invoiceRepo.findById(invoiceId).orElseThrow());
//        payment.setTenant(new Tenant());
//        payment.setPaymentDate(LocalDateTime.now());
//        payment.setAmount(amount);
//        payment.setPaymentMethod(method);
//        payment.setTransactionRef(UUID.randomUUID().toString());
//        return paymentRepo.save(payment);
//    }
//}


package com.realestate.leasetenant.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.realestate.leasetenant.enums.InvoiceStatus;
import com.realestate.leasetenant.enums.PaymentMethod;
import com.realestate.leasetenant.model.Invoice;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.model.Payment;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.repository.InvoiceRepository;
import com.realestate.leasetenant.repository.PaymentRepository;

@Service
public class BillingService {
    
    @Autowired
    private InvoiceRepository invoiceRepo;
    
    @Autowired
    private PaymentRepository paymentRepo;

    /**
     * ✅ ADDED THIS METHOD TO FIX THE COMPILATION ERROR
     * Fetches all invoices related to a specific tenant's lease parameters.
     */
    public List<Invoice> getInvoicesForTenant(Integer tenantId) {
        if (tenantId == null) {
            return Collections.emptyList();
        }
        // Grabs all system invoices and filters down to the ones belonging to this tenant's lease context
        return invoiceRepo.findAll().stream()
                .filter(invoice -> invoice.getLease() != null && 
                                   invoice.getLease().getTenantId() != null && 
                                   invoice.getLease().getTenantId().equals(tenantId))
                .toList();
    }

    public Invoice generateRentInvoice(Lease lease, BigDecimal amount) {
        Invoice invoice = new Invoice();
        invoice.setLease(lease);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusDays(10));
        invoice.setAmountDue(amount);
        invoice.setStatus(InvoiceStatus.UNPAID);
        return invoiceRepo.save(invoice);
    }

    public Payment recordPayment(Integer invoiceId, Integer tenantId, BigDecimal amount, PaymentMethod method) {
        Invoice invoice = invoiceRepo.findById(invoiceId).orElseThrow();
        invoice.setStatus(InvoiceStatus.PAID);
        invoiceRepo.save(invoice);

        Tenant tenant = new Tenant();
        tenant.setTenantId(tenantId);

        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setTenant(tenant);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setTransactionRef(UUID.randomUUID().toString());
        return paymentRepo.save(payment);
    }
}
