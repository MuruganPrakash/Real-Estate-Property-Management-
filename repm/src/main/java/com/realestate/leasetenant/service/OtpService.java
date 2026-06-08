package com.realestate.leasetenant.service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final JavaMailSender mailSender;
    private final Map<String, String> otpStore = new ConcurrentHashMap<>();
    private final Map<String, Long> otpExpiry = new ConcurrentHashMap<>();

    public OtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public String generateOtp(String email) {
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        otpStore.put(email.toLowerCase().trim(), otp);
        otpExpiry.put(email.toLowerCase().trim(), System.currentTimeMillis() + 5 * 60 * 1000); // 5 min
        return otp;
    }

    public boolean verifyOtp(String email, String otp) {
        String key = email.toLowerCase().trim();
        String stored = otpStore.get(key);
        Long expiry = otpExpiry.get(key);
        if (stored == null || expiry == null) return false;
        if (System.currentTimeMillis() > expiry) {
            otpStore.remove(key);
            otpExpiry.remove(key);
            return false;
        }
        if (stored.equals(otp.trim())) {
            otpStore.remove(key);
            otpExpiry.remove(key);
            return true;
        }
        return false;
    }

    @Async
    public void sendOtpEmail(String to, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("divyasri200421@gmail.com");
            message.setTo(to);
            message.setSubject("Tenura Space - Password Reset OTP 🔐");
            message.setText(
                "Hello,\n\n" +
                "Your OTP for password reset is: " + otp + "\n\n" +
                "This OTP is valid for 5 minutes.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "— Tenura Space"
            );
            mailSender.send(message);
            System.out.println("✅ OTP email sent to: " + to);
        } catch (Exception e) {
            System.out.println("❌ OTP Email Delivery Failed: " + e.getMessage());
        }
    }
}
