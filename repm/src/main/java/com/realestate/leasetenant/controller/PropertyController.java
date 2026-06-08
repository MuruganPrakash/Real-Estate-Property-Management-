//package com.realestate.leasetenant.controller;
//
//import java.util.List;
//
//import org.springframework.web.bind.annotation.*;
//
//import com.realestate.leasetenant.dto.PropertyDTO;
//import com.realestate.leasetenant.dto.PropertyResponseDTO;
//import com.realestate.leasetenant.dto.UpdatePropertyDTO;
//import com.realestate.leasetenant.model.Property;
//import com.realestate.leasetenant.service.PropertyService;
//
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api")
//public class PropertyController {
//
//    private final PropertyService service;
//
//    public PropertyController(PropertyService service) {
//        this.service = service;
//    }
//
//    // ✅ GET ALL
//    @GetMapping("/properties")
//    public List<Property> getAllProperties() {
//        return service.getAll();
//    }
//
//    // ✅ GET BY ID
//    @GetMapping("/property/{id}")
//    public Property getPropertyById(@PathVariable int id) {
//        return service.getById(id);
//    }
//
//    // ✅ CREATE
//    @PostMapping("/properties")
//    public PropertyResponseDTO saveProperty(@Valid @RequestBody PropertyDTO dto) {
//        return service.save(dto);
//    }
//
//    // ✅ UPDATE (PATCH)
//    @PatchMapping("/property/{id}")
//    public PropertyResponseDTO updateProperty(
//            @PathVariable int id,
//            @RequestBody UpdatePropertyDTO dto
//    ) {
//        return service.update(id, dto);
//    }
//
//    // ✅ DELETE
//    @DeleteMapping("/property/{id}")
//    public PropertyResponseDTO deleteProperty(@PathVariable int id) {
//
//        service.delete(id);
//
//        PropertyResponseDTO response = new PropertyResponseDTO();
//        response.setMessage("Property Deleted Successfully");
//        response.setTime(java.time.LocalDateTime.now().toString());
//
//        return response;
//    }
//}
