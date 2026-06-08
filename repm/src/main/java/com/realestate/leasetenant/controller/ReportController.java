package com.realestate.leasetenant.controller;

import com.realestate.leasetenant.dto.ReportRequestDTO;
import com.realestate.leasetenant.model.Lease;
import com.realestate.leasetenant.service.ReportService;
import com.realestate.leasetenant.service.LeaseService;
import com.realestate.leasetenant.service.BillingService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import com.realestate.leasetenant.model.Invoice;
import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.enums.InvoiceStatus;
import com.realestate.leasetenant.repository.InvoiceRepository;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.service.EmailService;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;
    private final LeaseService leaseService;
    private final BillingService billingService;
    private final InvoiceRepository invoiceRepo;
    private final TenantRepository tenantRepo;
    private final EmailService emailService;

    public ReportController(ReportService reportService, LeaseService leaseService, BillingService billingService, InvoiceRepository invoiceRepo, TenantRepository tenantRepo, EmailService emailService) {
        this.reportService = reportService;
        this.leaseService = leaseService;
        this.billingService = billingService;
        this.invoiceRepo = invoiceRepo;
        this.tenantRepo = tenantRepo;
        this.emailService = emailService;
    }

    @GetMapping({ "", "/", "/dashboard" })
    public String dashboard(Model model) {
        log.info("Enterprise Accountant request intercepted: Routing client viewpoint to primary management analytical control cockpit dashboard views.");
        
        model.addAttribute("occupancy", reportService.getOccupancyReport());
        model.addAttribute("delinquency", reportService.getDelinquencyAging());
        model.addAttribute("maintenance", reportService.getMaintenanceKpis());
        model.addAttribute("tax", reportService.getTaxReport());
        
        // Fetch all active system contracts to fill selection lists
        List<Lease> systemLeases = leaseService.getAllLeases();
        model.addAttribute("leases", systemLeases);

        // Invoice KPIs for accountant dashboard
        List<Invoice> allInvoices = invoiceRepo.findAll();
        long pendingInvoices = allInvoices.stream().filter(i -> i.getStatus() == InvoiceStatus.UNPAID).count();
        long paidInvoices = allInvoices.stream().filter(i -> i.getStatus() == InvoiceStatus.PAID).count();
        long overdueInvoices = allInvoices.stream().filter(i -> i.getStatus() == InvoiceStatus.OVERDUE).count();
        BigDecimal totalRevenue = allInvoices.stream()
                .filter(i -> i.getStatus() == InvoiceStatus.PAID)
                .map(Invoice::getAmountDue)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("pendingInvoices", pendingInvoices);
        model.addAttribute("paidInvoices", paidInvoices);
        model.addAttribute("overdueInvoices", overdueInvoices);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("allInvoices", allInvoices);
        
        log.info("Assembled structural metric collection models completely. Rendering target resource layout matrix.");
        return "reports/dashboard";
    }

    // New Endpoint: Direct routing link to open the invoice generator form view window
    @GetMapping("/invoice/new")
    public String showInvoiceForm(Model model) {
        log.info("Navigating accountant workflow to dispatch form workspace.");
        List<Lease> systemLeases = leaseService.getAllLeases();
        model.addAttribute("leases", systemLeases);
        return "accountant/generate-invoice";
    }

    // New Endpoint: Post handling logic mapping to submit dynamic invoices downstream
    @PostMapping("/invoice/create")
    public String processGenerateInvoice(@RequestParam("leaseId") Integer leaseId,
                                         @RequestParam("amountDue") BigDecimal amountDue,
                                         RedirectAttributes ra) {
        log.info("Processing billing creation request stream target for Lease Reference Record: {}", leaseId);
        try {
            Lease selectedLease = leaseService.getAllLeases().stream()
                    .filter(l -> l.getLeaseId().equals(leaseId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Target Lease contract profile not found."));

            // Invokes the generation logic pattern inside BillingService
            billingService.generateRentInvoice(selectedLease, amountDue);
            
            ra.addFlashAttribute("successFlash", "Billing Statement dispatched and applied directly to Tenant Portal views! 📑");
        } catch (Exception e) {
            log.error("Failed to compile financial billing ledger statement record.", e);
            ra.addFlashAttribute("errorFlash", "Invoice Dispatch Error: " + e.getMessage());
        }
        return "redirect:/reports/dashboard";
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@ModelAttribute ReportRequestDTO request) {
        log.info("Accountant action verified: Processing a custom data extract task event pipeline.");
        byte[] file = reportService.exportReport(request);

        String format = request.getFormat() != null ? request.getFormat().toUpperCase() : "CSV";
        String reportType = request.getReportType().toLowerCase();
        String filename = "PDF".equals(format) ? reportType + ".pdf" : reportType + ".csv";
        MediaType mediaType = "PDF".equals(format) ? MediaType.APPLICATION_PDF : MediaType.TEXT_PLAIN;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(mediaType)
                .body(file);
    }

    @PostMapping("/invoice/send-reminder")
    public String sendPaymentReminder(@RequestParam("invoiceId") Integer invoiceId, RedirectAttributes ra) {
        log.info("Sending payment reminder with late charges for Invoice ID: {}", invoiceId);
        try {
            Optional<Invoice> optInvoice = invoiceRepo.findById(invoiceId);
            if (optInvoice.isEmpty()) {
                ra.addFlashAttribute("errorFlash", "Invoice #INV-" + invoiceId + " not found.");
                return "redirect:/reports/dashboard";
            }

            Invoice invoice = optInvoice.get();
            if (invoice.getLease() == null || invoice.getLease().getTenantId() == null) {
                ra.addFlashAttribute("errorFlash", "No tenant linked to this invoice.");
                return "redirect:/reports/dashboard";
            }

            long daysOverdue = ChronoUnit.DAYS.between(invoice.getDueDate(), LocalDate.now());
            if (daysOverdue < 3) {
                ra.addFlashAttribute("errorFlash", "Invoice is not yet 3 days overdue. Reminder not sent.");
                return "redirect:/reports/dashboard";
            }

            // Calculate late fee: ₹500 per day overdue
            BigDecimal lateFeePerDay = new BigDecimal("500");
            BigDecimal totalLateFee = lateFeePerDay.multiply(BigDecimal.valueOf(daysOverdue));
            BigDecimal totalDueWithPenalty = invoice.getAmountDue().add(totalLateFee);

            Optional<Tenant> optTenant = tenantRepo.findById(invoice.getLease().getTenantId());
            if (optTenant.isEmpty()) {
                ra.addFlashAttribute("errorFlash", "Tenant record not found for this invoice.");
                return "redirect:/reports/dashboard";
            }

            Tenant tenant = optTenant.get();
            String tenantEmail = tenant.getEmail();
            String tenantName = tenant.getFirstName() + " " + tenant.getLastName();

            // Send reminder email
            String emailBody = "Dear " + tenantName + ",\n\n" +
                    "This is a payment reminder from Tenura Space.\n\n" +
                    "Invoice #INV-" + invoiceId + " was due on " + invoice.getDueDate() + ".\n" +
                    "It is now " + daysOverdue + " days overdue.\n\n" +
                    "Original Amount Due: ₹" + invoice.getAmountDue() + "\n" +
                    "Late Fee (₹50/day x " + daysOverdue + " days): ₹" + totalLateFee + "\n" +
                    "Total Amount Due (with penalty): ₹" + totalDueWithPenalty + "\n\n" +
                    "Please make your payment immediately to avoid further charges.\n\n" +
                    "Payment Portal: http://localhost:8081/login\n\n" +
                    "Thank you,\nTenura Space Accounts Team";

            emailService.sendReminderEmail(tenantEmail, emailBody, invoiceId);

            // Update invoice amount to include late fee
            invoice.setAmountDue(totalDueWithPenalty);
            invoiceRepo.save(invoice);

            log.info("Reminder sent to {} with late fee ₹{} for Invoice #{}", tenantEmail, totalLateFee, invoiceId);
            ra.addFlashAttribute("successFlash", "Payment reminder sent to " + tenantName + " (" + tenantEmail + ") with ₹" + totalLateFee + " late charges applied!");
        } catch (Exception e) {
            log.error("Failed to send payment reminder", e);
            ra.addFlashAttribute("errorFlash", "Error sending reminder: " + e.getMessage());
        }
        return "redirect:/reports/dashboard";
    }
}