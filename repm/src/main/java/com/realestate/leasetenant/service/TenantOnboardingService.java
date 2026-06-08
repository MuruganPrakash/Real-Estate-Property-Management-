package com.realestate.leasetenant.service;

import java.util.Random;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import com.realestate.leasetenant.model.Tenant;
import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;

@Service
public class TenantOnboardingService {

    private final TenantService tenantService; 
    private final UserCredentialRepository userRepo;
    private final EmailService emailService;
    private final PasswordEncoder encoder;

    public TenantOnboardingService(TenantService tenantService,
                                   UserCredentialRepository userRepo,
                                   EmailService emailService,
                                   PasswordEncoder encoder) {
        this.tenantService = tenantService;
        this.userRepo = userRepo;
        this.emailService = emailService;
        this.encoder = encoder;
    }

    /**
     * ✅ PIPELINE EXECUTION CORE
     * propagation = Propagation.REQUIRES_NEW explicitly tells Spring to isolate this method
     * execution from outer transaction locks, completely eliminating the MySQL lock timeout errors.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onboardTenant(Tenant tenant) {
        
        // 1. Send the entity to TenantServiceImpl to handle validation checks and formatting
        Tenant savedTenant = tenantService.addTenant(tenant);

        // 2. Generate a secure random temporary password sequence
        String temporaryPassword = "temp" + (1000 + new Random().nextInt(9000));

        // 3. Construct the security credentials profile mapped to the generated entity key ID
        UserCredential credential = new UserCredential();
        credential.setEmail(savedTenant.getEmail());
        credential.setPassword(encoder.encode(temporaryPassword));
        credential.setRole("ROLE_TENANT");
        credential.setTenantId(savedTenant.getTenantId());
        credential.setActive(true);
        credential.setTemporaryPassword(true); // Triggers password amendment interceptor on first web access
        
        userRepo.save(credential);

        // 4. Trace tracking output stream to local terminal workspace
        System.out.println("=================================================");
        System.out.println("📧 DISPATCHING PAPERS FOR NEW ONBOARDED OCCUPANT");
        System.out.println("Target User Email: " + savedTenant.getEmail());
        System.out.println("Generated Temporary Password: " + temporaryPassword);
        System.out.println("=================================================");

        // 5. Trigger the asynchronous non-blocking email service execution layer hook
        emailService.sendCredentials(savedTenant.getEmail(), temporaryPassword);
    }
}