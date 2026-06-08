package com.realestate.leasetenant.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.realestate.leasetenant.enums.InvoiceStatus;
import com.realestate.leasetenant.enums.LeaseStatus;
import com.realestate.leasetenant.model.Invoice;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.repository.InvoiceRepository;
import com.realestate.leasetenant.repository.LeaseRepository;

/**
 * Scheduled service that automatically generates invoices for active leases
 * and marks unpaid invoices as OVERDUE after 10 days past due date.
 *
 * Logic:
 * - Each lease has a startDate (e.g., 15th). Every month on that same day,
 *   a new invoice is auto-generated with a due date of 10 days later.
 * - If the invoice is not paid within 10 days of the due date, it becomes OVERDUE.
 * - On startup, generates any missed invoices for past billing cycles.
 */
@Service
public class InvoiceSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceSchedulerService.class);

    @Autowired
    private LeaseRepository leaseRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    /**
     * On application startup, generate any missed invoices for active leases.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void generateMissedInvoicesOnStartup() {
        log.info("Checking for missed invoices on startup...");
        generateMissedInvoices();
        markOverdueInvoices();
    }

    /**
     * Runs every day at 12:00 AM to generate invoices for active leases
     * whose billing day matches today's day-of-month, and also catch up on any missed ones.
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void generateMonthlyInvoices() {
        log.info("Invoice Scheduler running for date: {}", LocalDate.now());
        generateMissedInvoices();
    }

    /**
     * Generates invoices for all missed billing cycles of active leases.
     * For each active lease, calculates all billing dates from start to today
     * and creates invoices for any that don't already exist.
     */
    private void generateMissedInvoices() {
        LocalDate today = LocalDate.now();

        List<Lease> activeLeases = leaseRepository.findAll().stream()
                .filter(lease -> lease.getLeaseStatus() == LeaseStatus.ACTIVE)
                .filter(lease -> lease.getStartDate() != null)
                .filter(lease -> !lease.getStartDate().isAfter(today))
                .toList();

        for (Lease lease : activeLeases) {
            LocalDate startDate = lease.getStartDate();
            LocalDate endDate = lease.getEndDate();
            int billingDay = startDate.getDayOfMonth();

            // Generate invoice for each billing cycle from start date up to today
            LocalDate billingDate = startDate;
            while (!billingDate.isAfter(today) && !billingDate.isAfter(endDate)) {
                // Check if invoice already exists for this lease and billing date
                List<Invoice> existing = invoiceRepository.findByLeaseLeaseIdAndInvoiceDate(lease.getLeaseId(), billingDate);
                if (existing.isEmpty()) {
                    Invoice invoice = new Invoice();
                    invoice.setLease(lease);
                    invoice.setInvoiceDate(billingDate);
                    invoice.setDueDate(billingDate.plusDays(10));
                    invoice.setAmountDue(lease.getMonthlyRent());
                    invoice.setStatus(InvoiceStatus.UNPAID);
                    invoiceRepository.save(invoice);

                    log.info("Generated missed invoice for lease {} on {}, due date: {}",
                            lease.getLeaseId(), billingDate, billingDate.plusDays(10));
                }

                // Move to next month's billing date
                billingDate = billingDate.plusMonths(1);
                // Adjust day for months with fewer days
                int lastDay = billingDate.lengthOfMonth();
                billingDate = billingDate.withDayOfMonth(Math.min(billingDay, lastDay));
            }
        }
    }

    /**
     * Runs every day at 1:00 AM to mark UNPAID invoices as OVERDUE
     * if today is past their due date.
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void markOverdueInvoices() {
        LocalDate today = LocalDate.now();

        List<Invoice> overdueInvoices = invoiceRepository.findByStatusAndDueDateBefore(InvoiceStatus.UNPAID, today);

        for (Invoice invoice : overdueInvoices) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
            invoiceRepository.save(invoice);
            log.info("Invoice {} marked as OVERDUE (due date was {})", invoice.getInvoiceId(), invoice.getDueDate());
        }

        if (!overdueInvoices.isEmpty()) {
            log.info("Total invoices marked OVERDUE: {}", overdueInvoices.size());
        }
    }
}
