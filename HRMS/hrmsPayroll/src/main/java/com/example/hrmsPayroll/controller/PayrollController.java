package com.example.hrmsPayroll.controller;

import java.util.List;

import com.example.hrmsPayroll.entity.Payroll;
import com.example.hrmsPayroll.service.PayrollService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    // Calculate Salary

    @PostMapping("/calculate")
    public ResponseEntity<Payroll> calculateSalary(
            @RequestParam Long employeeId,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam int totalWorkingDays,
            @RequestParam int presentDays) {

        return ResponseEntity.ok(
                payrollService.calculateSalary(
                        employeeId,
                        month,
                        year,
                        totalWorkingDays,
                        presentDays
                )
        );
    }

    // Get Payroll History

    @GetMapping({"/history/{employeeId}", "/employee/{employeeId}"})
    public ResponseEntity<List<Payroll>> getPayrollHistory(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                payrollService.getPayrollHistory(employeeId)
        );
    }


    // Calculate Salary from Attendance (totalWorkingDays optional: defaults to Mon-Fri of the month)

    @PostMapping("/calculate-from-attendance")
    public ResponseEntity<Payroll> calculateFromAttendance(
            @RequestParam long empId,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false) Integer totalWorkingDays) {

        return ResponseEntity.ok(
                payrollService.calculateSalaryFromAttendance(
                        empId,
                        month,
                        year,
                        totalWorkingDays
                )
        );
    }

}
