//package com.realestate.leasetenant.controller;
//
//import java.util.List;
//import org.springframework.web.bind.annotation.*;
//import com.realestate.leasetenant.dto.UnitDTO;
//import com.realestate.leasetenant.dto.UnitResponseDTO;
//import com.realestate.leasetenant.model.Unit;
//import com.realestate.leasetenant.service.UnitService;
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api")
//public class UnitController {
//
//    private final UnitService service;
//
//    public UnitController(UnitService service) {
//        this.service = service;
//    }
//
//    @PostMapping("/units")
//    public UnitResponseDTO addUnit(@Valid @RequestBody UnitDTO dto) {
//        return service.saveUnit(dto);
//    }
//
//    @GetMapping("/units")
//    public List<Unit> getUnits() {
//        return service.getAllUnits();
//    }
//}