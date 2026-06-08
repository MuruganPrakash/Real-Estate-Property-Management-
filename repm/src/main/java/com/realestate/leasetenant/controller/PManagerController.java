package com.realestate.leasetenant.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.realestate.leasetenant.dto.PropertyDTO;
import com.realestate.leasetenant.dto.UpdatePropertyDTO;
import com.realestate.leasetenant.dto.PropertyResponseDTO;
import com.realestate.leasetenant.dto.UnitDTO;
import com.realestate.leasetenant.model.Property;
import com.realestate.leasetenant.model.Unit;
import com.realestate.leasetenant.service.PropertyService;
import com.realestate.leasetenant.service.UnitService;

import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/manager")
public class PManagerController {

    private final PropertyService propertyService;
    private final UnitService unitService;

    public PManagerController(PropertyService propertyService, UnitService unitService) {
        this.propertyService = propertyService;
        this.unitService = unitService;
    }

    // ✅ DASHBOARD METRICS INDEX
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Unit> units = unitService.getAllUnits();
        int totalProperties = propertyService.getAll().size();
        int totalUnits = units.size();

        long availableUnits = units.stream()
                .filter(u -> u.getAvailabilityStatus() != null && u.getAvailabilityStatus().name().equals("AVAILABLE"))
                .count();

        long occupiedUnits = units.stream()
                .filter(u -> u.getAvailabilityStatus() != null && u.getAvailabilityStatus().name().equals("OCCUPIED"))
                .count();

        model.addAttribute("pageTitle", "Manager Dashboard");
        model.addAttribute("content", "module1/dashboard.html");
        model.addAttribute("totalProperties", totalProperties);
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("availableUnits", availableUnits);
        model.addAttribute("occupiedUnits", occupiedUnits);

        return "module1/base";
    }

    // ==========================================
    // 🏢 PROPERTY PORTFOLIO HUB READ/WRITE/EDIT
    // ==========================================

    @GetMapping("/properties")
    public String viewProperties(Model model) {
        model.addAttribute("pageTitle", "Manage Properties Directory");
        model.addAttribute("properties", propertyService.getAll());
        model.addAttribute("content", "module1/property_list.html");
        return "module1/base";
    }

    @GetMapping("/properties/add")
    public String showAddPropertyForm(Model model) {
        model.addAttribute("pageTitle", "Integrate Fresh Property Asset");
        model.addAttribute("propertyDTO", new PropertyDTO());
        model.addAttribute("content", "module1/property_add.html");
        return "module1/base";
    }

    @PostMapping("/properties/add")
    public String saveProperty(
            @Valid @ModelAttribute("propertyDTO") PropertyDTO dto,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes ra) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                dto.setImagePath(saveFile(imageFile, "properties"));
            }
            propertyService.save(dto);
            ra.addFlashAttribute("success", "Property portfolio asset successfully registered! 🏢");
            return "redirect:/manager/properties";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Aborted: " + e.getMessage());
            return "redirect:/manager/properties/add";
        }
    }

    @GetMapping("/properties/edit/{id}")
    public String showEditPropertyForm(@PathVariable int id, Model model) {
        Property property = propertyService.getById(id);
        
        UpdatePropertyDTO dto = new UpdatePropertyDTO();
        dto.setName(property.getName());
        dto.setAddress(property.getAddress());
        dto.setCity(property.getCity());
        dto.setState(property.getState());
        dto.setZipCode(property.getZipCode());
        dto.setOwnerId(property.getOwnerId());
        dto.setStatus(property.getStatus().name());

        model.addAttribute("pageTitle", "Modify Asset Parameters");
        model.addAttribute("propertyId", id);
        model.addAttribute("propertyDTO", dto);
        model.addAttribute("existingImage", property.getImagePath());
        model.addAttribute("content", "module1/property_edit.html");
        return "module1/base";
    }

    @PostMapping("/properties/edit/{id}")
    public String updateProperty(
            @PathVariable int id,
            @Valid @ModelAttribute("propertyDTO") UpdatePropertyDTO dto,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes ra) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                dto.setImagePath(saveFile(imageFile, "properties"));
            }
            PropertyResponseDTO response = propertyService.update(id, dto);
            ra.addFlashAttribute("success", "Property parameters synchronized perfectly! 🎯");
            return "redirect:/manager/properties";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to update: " + e.getMessage());
            return "redirect:/manager/properties/edit/" + id;
        }
    }

    @GetMapping("/properties/delete/{id}")
    public String deleteProperty(@PathVariable int id, RedirectAttributes ra) {
        try {
            propertyService.delete(id);
            ra.addFlashAttribute("success", "Asset completely unmapped. 🛑");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Deletion restriction: " + e.getMessage());
        }
        return "redirect:/manager/properties";
    }

    // ==========================================
    // 🏠 INDEPENDENT UNIT SLOTS READ/WRITE/EDIT
    // ==========================================

    @GetMapping("/units")
    public String viewUnits(Model model) {
        model.addAttribute("pageTitle", "Manage Space Hierarchies");
        model.addAttribute("units", unitService.getAllUnits());
        model.addAttribute("content", "module1/unit_list.html");
        return "module1/base";
    }

    @GetMapping("/units/add")
    public String showAddUnitForm(Model model) {
        model.addAttribute("pageTitle", "Onboard New Space Unit");
        model.addAttribute("unitDTO", new UnitDTO());
        model.addAttribute("properties", propertyService.getAll());
        model.addAttribute("content", "module1/unit_add.html");
        return "module1/base";
    }

    @PostMapping("/units/add")
    public String saveUnit(
            @Valid @ModelAttribute("unitDTO") UnitDTO dto,
            @RequestParam(value = "imageFile1", required = false) MultipartFile imageFile1,
            @RequestParam(value = "imageFile2", required = false) MultipartFile imageFile2,
            @RequestParam(value = "imageFile3", required = false) MultipartFile imageFile3,
            RedirectAttributes ra) {
        try {
            if (imageFile1 != null && !imageFile1.isEmpty()) dto.setImage1(saveFile(imageFile1, "units"));
            if (imageFile2 != null && !imageFile2.isEmpty()) dto.setImage2(saveFile(imageFile2, "units"));
            if (imageFile3 != null && !imageFile3.isEmpty()) dto.setImage3(saveFile(imageFile3, "units"));
            unitService.saveUnit(dto);
            ra.addFlashAttribute("success", "Independent space unit mapped and integrated perfectly! 🔑");
            return "redirect:/manager/units";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Aborted: " + e.getMessage());
            return "redirect:/manager/units/add";
        }
    }

    @GetMapping("/units/edit/{id}")
    public String showEditUnitForm(@PathVariable int id, Model model) {
        Unit unit = unitService.getAllUnits().stream()
                .filter(u -> u.getUnitId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Space unit record index #" + id + " not found."));

        UnitDTO dto = new UnitDTO();
        dto.setUnitNumber(unit.getUnitNumber());
        dto.setSquareFeet(unit.getSquareFeet());
        dto.setBedrooms(unit.getBedrooms());
        dto.setBathrooms(unit.getBathrooms().intValue());
        dto.setRentAmount(unit.getMonthlyRent().doubleValue());
        dto.setAvailabilityStatus(unit.getAvailabilityStatus().name());

        model.addAttribute("pageTitle", "Modify Space Unit Specifications");
        model.addAttribute("unitId", id);
        model.addAttribute("unitDTO", dto);
        // pass existing images so edit form can show previews
        model.addAttribute("existingImage1", unit.getImage1());
        model.addAttribute("existingImage2", unit.getImage2());
        model.addAttribute("existingImage3", unit.getImage3());
        model.addAttribute("content", "module1/unit_edit.html");
        return "module1/base";
    }

    @PostMapping("/units/edit/{id}")
    public String updateUnit(
            @PathVariable int id,
            @Valid @ModelAttribute("unitDTO") UnitDTO dto,
            @RequestParam(value = "imageFile1", required = false) MultipartFile imageFile1,
            @RequestParam(value = "imageFile2", required = false) MultipartFile imageFile2,
            @RequestParam(value = "imageFile3", required = false) MultipartFile imageFile3,
            RedirectAttributes ra) {
        try {
            if (imageFile1 != null && !imageFile1.isEmpty()) dto.setImage1(saveFile(imageFile1, "units"));
            if (imageFile2 != null && !imageFile2.isEmpty()) dto.setImage2(saveFile(imageFile2, "units"));
            if (imageFile3 != null && !imageFile3.isEmpty()) dto.setImage3(saveFile(imageFile3, "units"));
            unitService.updateUnitSpecifications(id, dto);
            ra.addFlashAttribute("success", "Space configuration values updated and synchronized perfectly! 🎯");
            return "redirect:/manager/units";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to compile specifications adjustments: " + e.getMessage());
            return "redirect:/manager/units/edit/" + id;
        }
    }

    // ==========================================
    // 📁 SHARED FILE UPLOAD HELPER
    // ==========================================

    /**
     * Saves an uploaded MultipartFile to uploads/{subfolder}/ on local disk.
     * Returns the URL path string to store in the database (e.g. /uploads/units/xyz.jpg).
     */
    private String saveFile(MultipartFile file, String subfolder) throws IOException {
        String originalName = file.getOriginalFilename();
        String extension = (originalName != null && originalName.contains("."))
                ? originalName.substring(originalName.lastIndexOf('.'))
                : ".jpg";
        String filename = subfolder + "_" + System.currentTimeMillis() + extension;
        Path uploadDir = Paths.get("uploads/" + subfolder);
        Files.createDirectories(uploadDir);
        Files.copy(file.getInputStream(), uploadDir.resolve(filename),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + subfolder + "/" + filename;
    }
}