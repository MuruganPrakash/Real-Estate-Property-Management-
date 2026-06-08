package com.realestate.leasetenant.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;
import com.realestate.leasetenant.service.OtpService;

@Controller
@RequestMapping("/forgot-password")
public class ForgotPasswordController {

    private final UserCredentialRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public ForgotPasswordController(UserCredentialRepository userRepo, PasswordEncoder passwordEncoder, OtpService otpService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
    }

    // Step 1: Show email form
    @GetMapping
    public String showForgotPasswordForm() {
        return "forgot_password";
    }

    // Step 2: Send OTP to email
    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam("email") String email, RedirectAttributes ra) {
        String normalizedEmail = email.toLowerCase().trim();
        UserCredential user = userRepo.findByEmail(normalizedEmail).orElse(null);

        if (user == null) {
            ra.addFlashAttribute("error", "No account found with this email address.");
            return "redirect:/forgot-password";
        }

        String otp = otpService.generateOtp(normalizedEmail);
        otpService.sendOtpEmail(normalizedEmail, otp);

        ra.addFlashAttribute("email", normalizedEmail);
        ra.addFlashAttribute("success", "OTP has been sent to your email. Please check your inbox.");
        return "redirect:/forgot-password/verify-otp";
    }

    // Step 3: Show OTP verification form
    @GetMapping("/verify-otp")
    public String showOtpForm(Model model) {
        return "verify_otp";
    }

    // Step 4: Verify OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("email") String email, @RequestParam("otp") String otp, RedirectAttributes ra) {
        String normalizedEmail = email.toLowerCase().trim();

        if (otpService.verifyOtp(normalizedEmail, otp)) {
            ra.addFlashAttribute("email", normalizedEmail);
            return "redirect:/forgot-password/reset";
        } else {
            ra.addFlashAttribute("error", "Invalid or expired OTP. Please try again.");
            ra.addFlashAttribute("email", normalizedEmail);
            return "redirect:/forgot-password/verify-otp";
        }
    }

    // Step 5: Show reset password form
    @GetMapping("/reset")
    public String showResetForm(Model model) {
        return "reset_password";
    }

    // Step 6: Save new password
    @PostMapping("/reset")
    public String resetPassword(@RequestParam("email") String email,
                                @RequestParam("newPassword") String newPassword,
                                RedirectAttributes ra) {
        String normalizedEmail = email.toLowerCase().trim();

        // Password validation
        if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 20
                || !newPassword.matches(".*[A-Z].*")
                || !newPassword.matches(".*[0-9].*")
                || !newPassword.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            ra.addFlashAttribute("error", "Password must be 8-20 characters with at least one uppercase letter, one number, and one special character.");
            ra.addFlashAttribute("email", normalizedEmail);
            return "redirect:/forgot-password/reset";
        }

        UserCredential user = userRepo.findByEmail(normalizedEmail).orElse(null);
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setTemporaryPassword(false);
            userRepo.save(user);
            ra.addFlashAttribute("success", "Password reset successfully! Please login with your new password.");
            return "redirect:/login";
        }

        ra.addFlashAttribute("error", "Something went wrong. Please try again.");
        return "redirect:/forgot-password";
    }
}
