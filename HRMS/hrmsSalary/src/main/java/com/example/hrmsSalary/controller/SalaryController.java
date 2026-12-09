package com.example.hrmsSalary.controller;

import java.util.List;

import com.example.hrmsSalary.entity.SalaryStructure;
import com.example.hrmsSalary.service.SalaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    // Add Salary Structure

    @PostMapping("/structure")
    public ResponseEntity<SalaryStructure> addSalaryStructure(
            @RequestBody SalaryStructure salaryStructure) {

        return ResponseEntity.ok(
                salaryService.addSalaryStructure(salaryStructure)
        );
    }

    // Update Salary Structure

    @PutMapping("/structure/{employeeId}")
    public ResponseEntity<SalaryStructure> updateSalaryStructure(
            @PathVariable Long employeeId,
            @RequestBody SalaryStructure salaryStructure) {

        return ResponseEntity.ok(
                salaryService.updateSalaryStructure(employeeId, salaryStructure)
        );
    }

    // Get Salary Structure

    @GetMapping("/structure/{employeeId}")
    public ResponseEntity<SalaryStructure> getSalaryStructure(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                salaryService.getSalaryStructure(employeeId)
        );
    }

    // Get All Salary Structures

    @GetMapping("/structure")
    public ResponseEntity<List<SalaryStructure>> getAllSalaryStructures() {

        return ResponseEntity.ok(
                salaryService.getAllSalaryStructures()
        );
    }
}
