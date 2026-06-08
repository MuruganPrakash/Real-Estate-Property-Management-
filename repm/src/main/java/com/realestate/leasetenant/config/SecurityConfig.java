//package com.realestate.leasetenant.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.boot.CommandLineRunner;
//
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import org.springframework.security.web.SecurityFilterChain;
//
//import com.realestate.leasetenant.model.UserCredential;
//import com.realestate.leasetenant.repository.UserCredentialRepository;
//
//import java.util.Collections;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private final UserCredentialRepository repo;
//    private final CustomAuthenticationSuccessHandler successHandler;
//
//    public SecurityConfig(UserCredentialRepository repo, CustomAuthenticationSuccessHandler successHandler) {
//        this.repo = repo;
//        this.successHandler = successHandler;
//        System.out.println("✅ SecurityConfig Loaded Successfully with Multi-Role Subsystem");
//    }
//
//    @Bean
//    public UserDetailsService userDetailsService() {
//        return username -> repo.findByEmail(username.toLowerCase().trim())
//                .map(user -> new User(
//                        user.getEmail(),
//                        user.getPassword(),
//                        user.isActive(),
//                        true, true, true,
//                        Collections.singletonList(new SimpleGrantedAuthority(user.getRole().trim().toUpperCase()))
//                ))
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//            .csrf(csrf -> csrf.disable())
//            .authorizeHttpRequests(auth -> auth
//                // ✅ FIXED: Added '/portal/force-reset' into the white-listed array to allow uninhibited role reset access
//                .requestMatchers("/", "/login", "/register", "/properties", "/units", "/request", "/portal/force-reset", "/css/**", "/js/**", "/images/**").permitAll()
//                .requestMatchers("/manager/**").hasAuthority("ROLE_PROPERTY_MANAGER")
//                .requestMatchers("/agent/**").hasAuthority("ROLE_LEASE_AGENT")
//                .requestMatchers("/maintenance/**").hasAuthority("ROLE_MAINTENANCE_TEAM")
//                .requestMatchers("/technician/**").hasAuthority("ROLE_TECHNICIAN")
//                .requestMatchers("/tenant/**").hasAuthority("ROLE_TENANT")
//                .anyRequest().authenticated()
//            )
//            .formLogin(form -> form
//                    .loginPage("/login")
//                    .successHandler(successHandler)
//                    .failureUrl("/login?error=true")
//                    .permitAll()
//            )
//            .logout(logout -> logout
//                    .logoutSuccessUrl("/login?logout")
//                    .permitAll()
//            );
//
//        return http.build();
//    }
//
//    @Bean
//    public CommandLineRunner init(UserCredentialRepository repo, PasswordEncoder encoder) {
//        return args -> {
//            if (repo.findByEmail("manager@gmail.com").isEmpty()) {
//                UserCredential manager = new UserCredential();
//                manager.setEmail("manager@gmail.com");
//                manager.setPassword(encoder.encode("manager123"));
//                manager.setRole("ROLE_PROPERTY_MANAGER");
//                manager.setActive(true);
//                manager.setTemporaryPassword(false);
//                repo.save(manager);
//                System.out.println("🌟 Default Property Manager Profile Generated -> manager@gmail.com / manager123");
//            }
//
//            if (repo.findByEmail("lease@gmail.com").isEmpty()) {
//                UserCredential lease = new UserCredential();
//                lease.setEmail("lease@gmail.com");
//                lease.setPassword(encoder.encode("lease123"));
//                lease.setRole("ROLE_LEASE_AGENT");
//                lease.setActive(true);
//                lease.setTemporaryPassword(false);
//                repo.save(lease);
//                System.out.println("🌟 Default Lease Agent Profile Generated -> lease@gmail.com / lease123");
//            }
//
//            if (repo.findByEmail("maint@gmail.com").isEmpty()) {
//                UserCredential maint = new UserCredential();
//                maint.setEmail("maint@gmail.com");
//                maint.setPassword(encoder.encode("maint123"));
//                maint.setRole("ROLE_MAINTENANCE_TEAM");
//                maint.setActive(true);
//                maint.setTemporaryPassword(false);
//                repo.save(maint);
//                System.out.println("🌟 Default Maintenance Team Profile Generated -> maint@gmail.com / maint123");
//            }
//
//            if (repo.findByEmail("tech@gmail.com").isEmpty()) {
//                UserCredential tech = new UserCredential();
//                tech.setEmail("tech@gmail.com");
//                tech.setPassword(encoder.encode("tech123"));
//                tech.setRole("ROLE_TECHNICIAN");
//                tech.setActive(true);
//                tech.setTemporaryPassword(false);
//                repo.save(tech);
//                System.out.println("🌟 Default Technician Profile Generated -> tech@gmail.com / tech123");
//            }
//        };
//    }
//}



package com.realestate.leasetenant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.CommandLineRunner;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.http.SessionCreationPolicy;

import com.realestate.leasetenant.model.UserCredential;
import com.realestate.leasetenant.repository.UserCredentialRepository;

import java.util.Collections;
import java.time.LocalDate;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserCredentialRepository repo;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(UserCredentialRepository repo, CustomAuthenticationSuccessHandler successHandler, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.repo = repo;
        this.successHandler = successHandler;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        System.out.println("✅ SecurityConfig Loaded Successfully with Multi-Role Subsystem + JWT");
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> repo.findByEmail(username.toLowerCase().trim())
                .map(user -> new User(
                        user.getEmail(),
                        user.getPassword(),
                        user.isActive(),
                        true, true, true,
                        Collections.singletonList(new SimpleGrantedAuthority(user.getRole().trim().toUpperCase()))
                ))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/properties", "/units", "/request", "/search", "/portal/force-reset", "/forgot-password/**", "/api/auth/**", "/css/**", "/js/**", "/images/**", "/uploads/**").permitAll()
                
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers("/reports/**").hasAuthority("ROLE_ACCOUNTANT")
                
                .requestMatchers("/manager/**").hasAuthority("ROLE_PROPERTY_MANAGER")
                .requestMatchers("/agent/**").hasAuthority("ROLE_LEASE_AGENT")
                .requestMatchers("/module3/**").hasAuthority("ROLE_MAINTENANCE_TEAM")
                .requestMatchers("/maintenance/**").hasAuthority("ROLE_MAINTENANCE_TEAM")
                .requestMatchers("/technician/**").hasAuthority("ROLE_TECHNICIAN")
                .requestMatchers("/tenant/**").hasAuthority("ROLE_TENANT")
                .requestMatchers("/billing/**", "/stripe/**").hasAuthority("ROLE_TENANT")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().authenticated()
            )
            // ❌ COMMENTED OUT — No more form login, JWT cookie handles authentication
            // .formLogin(form -> form
            //         .loginPage("/login")
            //         .successHandler(successHandler)
            //         .failureUrl("/login?error=true")
            //         .permitAll()
            // )
            // .logout(logout -> logout
            //         .logoutSuccessUrl("/login?logout")
            //         .permitAll()
            // )
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint((request, response, authException) -> {
                        // Redirect unauthenticated users to login page
                        response.sendRedirect("/login");
                    })
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        response.sendRedirect("/login?accessDenied=true");
                    })
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CommandLineRunner init(UserCredentialRepository repo, PasswordEncoder encoder) {
        return args -> {
            // Seed Profile for your testing module: Accountant Workspace Environment
        	if (repo.findByEmail("admin@gmail.com").isEmpty()) {
                UserCredential admin = new UserCredential();
                admin.setEmail("admin@gmail.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                admin.setActive(true);
                admin.setTemporaryPassword(false);
                repo.save(admin);
                System.out.println("🌟 Super Admin Profile Generated -> admin@gmail.com / admin123");
            }
        	
            if (repo.findByEmail("accountant@gmail.com").isEmpty()) {
                UserCredential accountant = new UserCredential();
                accountant.setEmail("accountant@gmail.com");
                accountant.setPassword(encoder.encode("accountant123"));
                accountant.setRole("ROLE_ACCOUNTANT");
                accountant.setActive(true);
                accountant.setTemporaryPassword(false);
                repo.save(accountant);
                System.out.println("🌟 Default Accountant Profile Generated -> accountant@gmail.com / accountant123");
            }

            if (repo.findByEmail("manager@gmail.com").isEmpty()) {
                UserCredential manager = new UserCredential();
                manager.setEmail("manager@gmail.com");
                manager.setPassword(encoder.encode("manager123"));
                manager.setRole("ROLE_PROPERTY_MANAGER");
                manager.setActive(true);
                manager.setTemporaryPassword(false);
                repo.save(manager);
                System.out.println("🌟 Default Property Manager Profile Generated -> manager@gmail.com / manager123");
            }

            if (repo.findByEmail("lease@gmail.com").isEmpty()) {
                UserCredential lease = new UserCredential();
                lease.setEmail("lease@gmail.com");
                lease.setPassword(encoder.encode("lease123"));
                lease.setRole("ROLE_LEASE_AGENT");
                lease.setActive(true);
                lease.setTemporaryPassword(false);
                repo.save(lease);
                System.out.println("🌟 Default Lease Agent Profile Generated -> lease@gmail.com / lease123");
            }

            if (repo.findByEmail("maint@gmail.com").isEmpty()) {
                UserCredential maint = new UserCredential();
                maint.setEmail("maint@gmail.com");
                maint.setPassword(encoder.encode("maint123"));
                maint.setRole("ROLE_MAINTENANCE_TEAM");
                maint.setActive(true);
                maint.setTemporaryPassword(false);
                repo.save(maint);
                System.out.println("🌟 Default Maintenance Team Profile Generated -> maint@gmail.com / maint123");
            }

            if (repo.findByEmail("tech@gmail.com").isEmpty()) {
                UserCredential tech = new UserCredential();
                tech.setEmail("tech@gmail.com");
                tech.setPassword(encoder.encode("tech123"));
                tech.setRole("ROLE_TECHNICIAN");
                tech.setActive(true);
                tech.setTemporaryPassword(false);
                repo.save(tech);
                System.out.println("🌟 Default Technician Profile Generated -> tech@gmail.com / tech123");
            }
            
         // Add this inside the init method alongside your other roles (manager, accountant, etc.)
            if (repo.findByEmail("tenant@gmail.com").isEmpty()) {
                UserCredential tenantUser = new UserCredential();
                tenantUser.setEmail("tenant@gmail.com");
                tenantUser.setPassword(encoder.encode("tenant123")); // Generates the correct BCrypt hash cleanly
                tenantUser.setRole("ROLE_TENANT");
                tenantUser.setActive(true);
                tenantUser.setTemporaryPassword(false);
                tenantUser.setTenantId(50); // Maps accurately to Arun Kumar's record in your tenant table
                repo.save(tenantUser);
                System.out.println("🌟 Default Tenant Profile Generated -> tenant@gmail.com / tenant123");
            }
        };
    }
}