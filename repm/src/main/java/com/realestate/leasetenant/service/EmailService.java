package com.realestate.leasetenant.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async; // ✅ ADDED
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ✅ SEND LOGIN CREDENTIALS (APPROVE REQUEST)
    @Async // 🚀 RUNS IN THE BACKGROUND: Eliminates connection timeout starvation freezes!
    public void sendCredentials(String to, String password) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom("divyasri200421@gmail.com");
            message.setTo(to);
            message.setSubject("Your Tenant Login Credentials ✅");

            message.setText(
                    "Welcome to Rental System ✅\n\n" +
                    "Your request has been APPROVED.\n\n" +
                    "Login Email: " + to + "\n" +
                    "Password: " + password + "\n\n" +
                    "Login here: http://localhost:8081/login\n\n" +
                    "Thank you ✅"
            );

            mailSender.send(message);
            System.out.println("✅ Credentials email sent to: " + to);

        } catch (Exception e) {
            System.out.println("❌ Background Email Delivery Dropped (Network/Firewall restriction): " + e.getMessage());
        }
    }
 // ✅ SEND STAFF LOGIN CREDENTIALS
    @Async // 🚀 Runs asynchronously in the background
    public void sendStaffCredentials(String to, String password, String role) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("divyasri200421@gmail.com");
            message.setTo(to);
            message.setSubject("Tenura Space - Employee Profile Provisioned 🔑");

            message.setText(
                "Welcome to the Tenura Space Team! ✅\n\n" +
                "The Master Administrator has provisioned an internal profile account for you.\n\n" +
                "Your Workspace Credentials:\n" +
                "--------------------------------------------------\n" +
                "Portal Login URL: http://localhost:8081/login\n" +
                "Username / Email: " + to + "\n" +
                "Temporary Password: " + password + "\n" +
                "Assigned System Role: " + role + "\n" +
                "--------------------------------------------------\n\n" +
                "Please use your assigned system role from the dropdown when logging in.\n\n" +
                "Thank you ✅"
            );

            mailSender.send(message);
            System.out.println("✅ Employee credentials email sent to: " + to);
        } catch (Exception e) {
            System.out.println("❌ Background Staff Email Delivery Dropped: " + e.getMessage());
        }
    }
    // ✅ SEND LEASE CREATION EMAIL
    @Async // 🚀 RUNS IN THE BACKGROUND: Prevents lease generation forms from hanging!
    public void sendLeaseCreated(String to, String details) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom("divyasri200421@gmail.com");
            message.setTo(to);
            message.setSubject("Lease Created ✅");

            message.setText(
                    "Your lease has been created successfully.\n\n" +
                    details + "\n\nThank you ✅"
            );

            mailSender.send(message);
            System.out.println("✅ Lease email sent to: " + to);

        } catch (Exception e) {
            System.out.println("❌ Background Lease Email Delivery Dropped (Network/Firewall restriction): " + e.getMessage());
        }
        
    }

    // ✅ SEND PAYMENT REMINDER WITH LATE CHARGES
    @Async
    public void sendReminderEmail(String to, String body, Integer invoiceId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("divyasri200421@gmail.com");
            message.setTo(to);
            message.setSubject("⚠️ Payment Overdue - Invoice #INV-" + invoiceId + " | Late Charges Applied");
            message.setText(body);

            mailSender.send(message);
            System.out.println("✅ Payment reminder email sent to: " + to + " for Invoice #INV-" + invoiceId);
        } catch (Exception e) {
            System.out.println("❌ Reminder Email Delivery Failed: " + e.getMessage());
        }
    }
}