package com.realestate.leasetenant.controller;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
 
import com.realestate.leasetenant.enums.AvailabilityStatus;
import com.realestate.leasetenant.enums.LeaseStatus;
import com.realestate.leasetenant.model.Payment;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.model.TenantRequest;
import com.realestate.leasetenant.repository.LeaseRepository;
import com.realestate.leasetenant.repository.PaymentRepository;
import com.realestate.leasetenant.repository.PropertyRepository;
import com.realestate.leasetenant.repository.TenantRepository;
import com.realestate.leasetenant.repository.UnitRepository;
import com.realestate.leasetenant.repository.WorkOrderRepository;
import com.realestate.leasetenant.service.TenantRequestService;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
 
@Controller
public class PublicController {
 
    private final TenantRequestService requestService;
    private final PropertyRepository propertyRepo;
    private final UnitRepository unitRepo;
    private final LeaseRepository leaseRepo;
    private final TenantRepository tenantRepo;
    private final PaymentRepository paymentRepo;
    private final WorkOrderRepository workOrderRepo;
 
    public PublicController(TenantRequestService requestService,
                            PropertyRepository propertyRepo,
                            UnitRepository unitRepo,
                            LeaseRepository leaseRepo,
                            TenantRepository tenantRepo,
                            PaymentRepository paymentRepo,
                            WorkOrderRepository workOrderRepo) {
        this.requestService = requestService;
        this.propertyRepo = propertyRepo;
        this.unitRepo = unitRepo;
        this.leaseRepo = leaseRepo;
        this.tenantRepo = tenantRepo;
        this.paymentRepo = paymentRepo;
        this.workOrderRepo = workOrderRepo;
    }
 
    @GetMapping("/")
    public String home(@RequestParam(value = "q", required = false, defaultValue = "") String q, Model model) {
        model.addAttribute("companyName", "Tenura Space");

        long totalProperties = 0;
        long totalUnits = 0;
        long availableUnits = 0;
        long occupiedUnits = 0;
        long activeLeases = 0;
        long totalLeases = 0;
        long totalTenants = 0;
        long openWorkOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        List<Property> pList = new ArrayList<>();
        List<Unit> allUnits = new ArrayList<>();
        List<Property> searchResults = new ArrayList<>();
        List<Unit> unitResults = new ArrayList<>();

        try {
            if (propertyRepo != null) {
                totalProperties = propertyRepo.count();
                pList = propertyRepo.findAll();
            }
            if (unitRepo != null) {
                allUnits = unitRepo.findAll();
                totalUnits = allUnits.size();
                availableUnits = allUnits.stream()
                        .filter(u -> u.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE)
                        .count();
                occupiedUnits = allUnits.stream()
                        .filter(u -> u.getAvailabilityStatus() == AvailabilityStatus.OCCUPIED)
                        .count();
            }
            if (leaseRepo != null) {
                totalLeases = leaseRepo.count();
                activeLeases = leaseRepo.findAll().stream()
                        .filter(l -> l.getLeaseStatus() == LeaseStatus.ACTIVE)
                        .count();
            }
            if (tenantRepo != null) {
                totalTenants = tenantRepo.count();
            }
            if (paymentRepo != null) {
                totalRevenue = paymentRepo.findAll().stream()
                        .map(Payment::getAmount)
                        .filter(a -> a != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            if (workOrderRepo != null) {
                openWorkOrders = workOrderRepo.count();
            }

            // ── Inline search ──────────────────────────────────────────
            if (!q.trim().isEmpty()) {
                String lq = q.trim().toLowerCase();
                if (propertyRepo != null) {
                    searchResults = propertyRepo.findAll().stream()
                        .filter(p ->
                            (p.getName()    != null && p.getName().toLowerCase().contains(lq)) ||
                            (p.getAddress() != null && p.getAddress().toLowerCase().contains(lq)) ||
                            (p.getCity()    != null && p.getCity().toLowerCase().contains(lq)) ||
                            (p.getState()   != null && p.getState().toLowerCase().contains(lq)) ||
                            (p.getZipCode() != null && p.getZipCode().toLowerCase().contains(lq))
                        ).toList();
                }
                if (unitRepo != null) {
                    unitResults = unitRepo.findAll().stream()
                        .filter(u ->
                            (u.getUnitNumber() != null && u.getUnitNumber().toLowerCase().contains(lq)) ||
                            (u.getProperty()   != null && u.getProperty().getName() != null &&
                             u.getProperty().getName().toLowerCase().contains(lq)) ||
                            (u.getProperty()   != null && u.getProperty().getCity() != null &&
                             u.getProperty().getCity().toLowerCase().contains(lq))
                        ).toList();
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Safe Catch: Homepage data loading error - " + e.getMessage());
        }

        model.addAttribute("totalProperties", totalProperties);
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("totalUnitsAvailable", availableUnits);
        model.addAttribute("occupiedUnits", occupiedUnits);
        model.addAttribute("activeLeasedApartments", activeLeases);
        model.addAttribute("totalLeases", totalLeases);
        model.addAttribute("totalTenants", totalTenants);
        model.addAttribute("openWorkOrders", openWorkOrders);
        model.addAttribute("totalLeaseRevenue", totalRevenue);

        // Monthly revenue for bar chart (real-time from DB)
        Map<Integer, BigDecimal> monthlyRevenue = new java.util.LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) monthlyRevenue.put(m, BigDecimal.ZERO);
        try {
            if (paymentRepo != null) {
                int currentYear = java.time.LocalDate.now().getYear();
                paymentRepo.findAll().stream()
                    .filter(p -> p.getPaymentDate() != null && p.getAmount() != null && p.getPaymentDate().getYear() == currentYear)
                    .forEach(p -> monthlyRevenue.merge(p.getPaymentDate().getMonthValue(), p.getAmount(), BigDecimal::add));
            }
        } catch (Exception e) { /* safe */ }
        BigDecimal maxMonthlyRevenue = monthlyRevenue.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        if (maxMonthlyRevenue.compareTo(BigDecimal.ZERO) == 0) maxMonthlyRevenue = BigDecimal.ONE;
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("maxMonthlyRevenue", maxMonthlyRevenue);

        model.addAttribute("properties", pList);
        model.addAttribute("allUnits", allUnits);
        // Map propertyId -> list of units for easy Thymeleaf access
        Map<Integer, List<Unit>> unitsByProperty = allUnits.stream()
                .filter(u -> u.getProperty() != null)
                .collect(Collectors.groupingBy(u -> u.getProperty().getPropertyId()));
        model.addAttribute("unitsByProperty", unitsByProperty);
        model.addAttribute("searchQuery", q);
        model.addAttribute("searchResults", searchResults);
        model.addAttribute("unitResults", unitResults);
        model.addAttribute("totalSearchResults", searchResults.size() + unitResults.size());
        model.addAttribute("tenantRequest", new TenantRequest());
        return "landingpage/home";
    }
 
    @GetMapping("/properties")
    public String properties(Model model) {
        List<Property> pList = new ArrayList<>();
        long pCount = 0;
        long uCount = 0;
 
        try {
            if (propertyRepo != null) {
                pList = propertyRepo.findAll();
                pCount = propertyRepo.count();
            }
            if (unitRepo != null) {
                uCount = unitRepo.count();
            }
        } catch (Exception e) {
            System.out.println("⚠️ Failed to load properties directory data.");
        }
 
        model.addAttribute("properties", pList);
        model.addAttribute("totalProperties", pCount);
        model.addAttribute("totalUnits", uCount);
        return "landingpage/properties";
    }
 
    // ✅ ENRICHED DYNAMIC UNITS DIRECTORY WITH METRIC SUMMARY BLOCKS
    @GetMapping("/units")
    public String units(@RequestParam(value = "propertyId", required = false) Integer propertyId, Model model) {
        List<Unit> uList = new ArrayList<>();
        String selectedPropertyName = "All Available Units Across Portfolio";
 
        try {
            if (propertyId != null) {
                uList = unitRepo.findAll().stream()
                        .filter(u -> u.getProperty() != null && u.getProperty().getPropertyId().equals(propertyId))
                        .toList();
                
                Property currentProperty = propertyRepo.findById(propertyId).orElse(null);
                if (currentProperty != null) {
                    selectedPropertyName = "Available Units in " + currentProperty.getName();
                }
            } else {
                uList = unitRepo.findAll();
            }
        } catch (Exception e) {
            System.out.println("⚠️ Failed to load unit inventory catalog updates.");
        }
 
        // Calculate aggregate runtime metrics dynamically
        long unitCount = uList.size();
        BigDecimal minRent = uList.stream()
                .map(Unit::getMonthlyRent)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
 
        BigDecimal totalRentSum = uList.stream()
                .map(Unit::getMonthlyRent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal avgRent = unitCount > 0
                ? totalRentSum.divide(BigDecimal.valueOf(unitCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
 
        model.addAttribute("units", uList);
        model.addAttribute("titleMessage", selectedPropertyName);
        model.addAttribute("unitCount", unitCount);
        model.addAttribute("avgRent", avgRent);
        model.addAttribute("minRent", minRent);
        return "landingpage/units";
    }
 
    @GetMapping("/search")
    public String search(@RequestParam(value = "q", required = false, defaultValue = "") String q, Model model) {
        String query = q.trim().toLowerCase();
        List<Property> matchedProperties = new ArrayList<>();
        List<Unit> matchedUnits = new ArrayList<>();

        try {
            if (!query.isEmpty()) {
                if (propertyRepo != null) {
                    matchedProperties = propertyRepo.findAll().stream()
                        .filter(p ->
                            (p.getName()    != null && p.getName().toLowerCase().contains(query)) ||
                            (p.getAddress() != null && p.getAddress().toLowerCase().contains(query)) ||
                            (p.getCity()    != null && p.getCity().toLowerCase().contains(query)) ||
                            (p.getState()   != null && p.getState().toLowerCase().contains(query)) ||
                            (p.getZipCode() != null && p.getZipCode().toLowerCase().contains(query))
                        ).toList();
                }
                if (unitRepo != null) {
                    matchedUnits = unitRepo.findAll().stream()
                        .filter(u ->
                            (u.getUnitNumber() != null && u.getUnitNumber().toLowerCase().contains(query)) ||
                            (u.getProperty()   != null && u.getProperty().getName() != null &&
                             u.getProperty().getName().toLowerCase().contains(query))
                        ).toList();
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Search error: " + e.getMessage());
        }

        model.addAttribute("q", q);
        model.addAttribute("matchedProperties", matchedProperties);
        model.addAttribute("matchedUnits", matchedUnits);
        model.addAttribute("totalResults", matchedProperties.size() + matchedUnits.size());
        model.addAttribute("companyName", "Tenura Space");
        return "landingpage/search";
    }

    @GetMapping("/request")
    public String requestForm(@RequestParam(required = false) Integer propertyId,
                              @RequestParam(required = false) Integer unitId,
                              Model model) {
        TenantRequest req = new TenantRequest();
        req.setPropertyId(propertyId);
        req.setUnitId(unitId);
        model.addAttribute("tenantRequest", req);
        return "landingpage/request";
    }
 
    @PostMapping("/request")
    public String saveRequest(@ModelAttribute("tenantRequest") TenantRequest request, RedirectAttributes ra) {
        requestService.save(request);
        ra.addFlashAttribute("message", "Your access request has been submitted successfully! An agent will review it shortly. ✅");
        return "redirect:/";
    }
}