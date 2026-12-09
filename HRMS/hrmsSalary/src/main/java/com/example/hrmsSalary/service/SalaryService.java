package com.example.hrmsSalary.service;

import java.math.BigDecimal;
import java.util.List;

import com.example.hrmsSalary.entity.SalaryStructure;
import com.example.hrmsSalary.repository.SalaryStructureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SalaryService {

    private final SalaryStructureRepository salaryRepository;

    public SalaryService(SalaryStructureRepository salaryRepository) {
        this.salaryRepository = salaryRepository;
    }

    // Add Salary Structure

    public SalaryStructure addSalaryStructure(SalaryStructure salaryStructure) {

        validate(salaryStructure);

        if (salaryRepository.findByEmployeeId(
                salaryStructure.getEmployeeId()).isPresent()) {

            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Salary structure already exists");
        }

        salaryStructure.setId(null);
        normalize(salaryStructure);
        return salaryRepository.save(salaryStructure);
    }

    // Update Salary Structure

    public SalaryStructure updateSalaryStructure(Long employeeId, SalaryStructure updated) {

        updated.setEmployeeId(employeeId);
        validate(updated);

        SalaryStructure existing = getSalaryStructure(employeeId);

        existing.setBasicSalary(updated.getBasicSalary());
        existing.setHra(updated.getHra());
        existing.setOtherAllowance(updated.getOtherAllowance());
        existing.setPf(updated.getPf());
        existing.setEsi(updated.getEsi());
        normalize(existing);

        return salaryRepository.save(existing);
    }

    // Get Salary Structure

    public SalaryStructure getSalaryStructure(Long employeeId) {

        return salaryRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Salary structure not found"));
    }

    public List<SalaryStructure> getAllSalaryStructures() {
        return salaryRepository.findAll();
    }

    // Helpers

    private void validate(SalaryStructure s) {

        if (s.getEmployeeId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Employee ID is required");
        }

        if (s.getBasicSalary() == null || s.getBasicSalary().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Basic salary must be greater than zero");
        }
    }

    // Missing optional components are stored as 0 so payroll never hits a null

    private void normalize(SalaryStructure s) {
        if (s.getHra() == null) s.setHra(BigDecimal.ZERO);
        if (s.getOtherAllowance() == null) s.setOtherAllowance(BigDecimal.ZERO);
        if (s.getPf() == null) s.setPf(BigDecimal.ZERO);
        if (s.getEsi() == null) s.setEsi(BigDecimal.ZERO);
    }
}
