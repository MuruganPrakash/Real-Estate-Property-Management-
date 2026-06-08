
package com.realestate.leasetenant.controller;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.realestate.leasetenant.enums.PaymentMethod;
import com.realestate.leasetenant.model.Payment;
import com.realestate.leasetenant.service.BillingService;

@Controller
@RequestMapping("/billing")
public class BillingController {
    
    @Autowired
    private BillingService billingService;

    // Direct Portal Simulated Entry point for processing a specific payment
    @GetMapping("/checkout")
    public String checkoutPage(@RequestParam("invoiceId") Integer invoiceId,
                               @RequestParam("tenantId") Integer tenantId,
                               @RequestParam("amount") BigDecimal amount,
                               Model model) {
        model.addAttribute("invoiceId", invoiceId);
        model.addAttribute("tenantId", tenantId);
        model.addAttribute("amount", amount);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "billing/checkout";
    }

    // Process payment and forward to receipt page
    @PostMapping("/payment")
    public String recordPayment(@RequestParam("invoiceId") Integer invoiceId,
                                @RequestParam("tenantId") Integer tenantId,
                                @RequestParam("amount") BigDecimal amount,
                                @RequestParam("method") PaymentMethod method,
                                Model model) {
        try {
            Payment payment = billingService.recordPayment(invoiceId, tenantId, amount, method);
            model.addAttribute("payment", payment);
            return "billing/success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Payment Processing Failed: " + e.getMessage());
            return "billing/failed";
        }
    }
}