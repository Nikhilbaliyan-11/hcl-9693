package com.example.hrmsPayroll.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "hrmsSalary")
public interface SalaryClient {

    @GetMapping("/api/salary/structure/{employeeId}")
    SalaryStructureResponse getSalaryStructure(@PathVariable("employeeId") Long employeeId);
}
