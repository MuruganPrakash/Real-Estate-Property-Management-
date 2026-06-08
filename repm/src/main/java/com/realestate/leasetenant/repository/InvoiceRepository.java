package com.realestate.leasetenant.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.leasetenant.enums.InvoiceStatus;
import com.realestate.leasetenant.model.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice,Integer>{
	List<Invoice> findByLeaseTenantId(Integer tenantId);
	List<Invoice> findByLeaseLeaseIdAndInvoiceDate(Integer leaseId, LocalDate invoiceDate);
	List<Invoice> findByStatusAndDueDateBefore(InvoiceStatus status, LocalDate date);
}
