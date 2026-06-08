package com.realestate.leasetenant.controller;

import java.math.BigDecimal;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.realestate.leasetenant.enums.PaymentMethod;
import com.realestate.leasetenant.model.Payment;
import com.realestate.leasetenant.service.BillingService;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@Controller
@RequestMapping("/stripe")
public class StripePaymentController {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Value("${stripe.public.key}")
    private String stripePublicKey;

    @Autowired
    private BillingService billingService;

    @PostMapping("/create-checkout-session")
    public String createCheckoutSession(@RequestParam("invoiceId") Integer invoiceId,
                                        @RequestParam("tenantId") Integer tenantId,
                                        @RequestParam("amount") BigDecimal amount,
                                        Model model) {
        try {
            Stripe.apiKey = stripeSecretKey;

            long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("http://localhost:8081/stripe/success?invoiceId=" + invoiceId + "&tenantId=" + tenantId + "&amount=" + amount + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl("http://localhost:8081/billing/checkout?invoiceId=" + invoiceId + "&tenantId=" + tenantId + "&amount=" + amount)
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("inr")
                                    .setUnitAmount(amountInCents)
                                    .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                            .setName("Invoice #INV-" + invoiceId + " - Rent Payment")
                                            .build())
                                    .build())
                            .build())
                    .build();

            Session session = Session.create(params);
            return "redirect:" + session.getUrl();

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Stripe Payment Failed: " + e.getMessage());
            return "billing/checkout";
        }
    }

    @GetMapping("/success")
    public String paymentSuccess(@RequestParam("invoiceId") Integer invoiceId,
                                 @RequestParam("tenantId") Integer tenantId,
                                 @RequestParam("amount") BigDecimal amount,
                                 @RequestParam(value = "session_id", required = false) String sessionId,
                                 Model model) {
        try {
            Payment payment = billingService.recordPayment(invoiceId, tenantId, amount, PaymentMethod.CARD);
            if (sessionId != null) {
                payment.setTransactionRef(sessionId);
            }
            model.addAttribute("payment", payment);
            return "billing/success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Payment recording failed: " + e.getMessage());
            return "billing/checkout";
        }
    }
}
