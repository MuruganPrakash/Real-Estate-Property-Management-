package com.realestate.leasetenant.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;

@Controller
public class SignupController {

    private final UserCredentialRepository userRepo;
    private final PasswordEncoder encoder;

    public SignupController(UserCredentialRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @GetMapping("/register")
    public String showSignupPage() {
        return "agent_signup";
    }

    @GetMapping("/agent/register")
    public String showAgentSignupPage() {
        return "agent_signup";
    }

    @PostMapping("/signup")
    public String handleAgentSignup(@RequestParam("email") String email,
                                    @RequestParam("password") String password,
                                    @RequestParam(value = "role", defaultValue = "ROLE_AGENT") String role,
                                    RedirectAttributes ra) {
        
        String sanitizedEmail = email.toLowerCase().trim();
        
        if (userRepo.findByEmail(sanitizedEmail).isPresent()) {
            ra.addFlashAttribute("error", "An administrative account with that email already exists!");
            return "redirect:/register";
        }

        UserCredential newUser = new UserCredential();
        newUser.setEmail(sanitizedEmail);
        newUser.setPassword(encoder.encode(password));
        newUser.setRole(role.trim().toUpperCase()); 
        newUser.setActive(true);
        newUser.setTemporaryPassword(true); // Forces password amendment page interceptor on first authentication loop

        userRepo.save(newUser);

        ra.addFlashAttribute("message", "Registration complete! Log in with your credentials to initialize your private master key 🚀");
        return "redirect:/login";
    }
}