package com.example.hrmsPayroll.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import com.example.hrmsPayroll.client.AttendanceClient;
import com.example.hrmsPayroll.client.AttendanceResponse;
import com.example.hrmsPayroll.client.SalaryClient;
import com.example.hrmsPayroll.client.SalaryStructureResponse;
import com.example.hrmsPayroll.entity.Payroll;
import com.example.hrmsPayroll.repository.PayrollRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final AttendanceClient attendanceClient;
    private final SalaryClient salaryClient;

    public PayrollService(
            PayrollRepository payrollRepository,
            AttendanceClient attendanceClient,
            SalaryClient salaryClient) {

        this.payrollRepository = payrollRepository;
        this.attendanceClient = attendanceClient;
        this.salaryClient = salaryClient;
    }

    // Payroll decided from attendance (Attendance service) + salary structure (Salary service)

    public Payroll calculateSalaryFromAttendance(
            Long empId,
            int month,
            int year,
            Integer totalWorkingDays) {

        validatePeriod(month, year);

        boolean defaulted = (totalWorkingDays == null);
        int workingDays = defaulted
                ? countWeekdays(month, year)
                : totalWorkingDays;

        AttendanceResponse attendance =
                attendanceClient.getMonthlyAttendance(
                        empId, month, year
                );

        int presentDays = attendance.getPresentDays();

        if (presentDays > workingDays) {
            if (!defaulted) {
                throw new IllegalArgumentException(
                        "Present days cannot exceed working days");
            }
            // weekend check-ins should not push attendance above the default working days
            presentDays = workingDays;
        }

        return calculateSalary(
                empId,
                month,
                year,
                workingDays,
                presentDays
        );
    }

    // Get Salary Structure (from Salary service)

    private SalaryStructureResponse getSalaryStructure(Long employeeId) {

        try {
            return salaryClient.getSalaryStructure(employeeId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Salary structure not found for employee " + employeeId
                            + ". Create it first via POST /api/salary/structure");
        }
    }

    private void validatePeriod(int month, int year) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid month");
        }

        if (year < 2000) {
            throw new IllegalArgumentException("Invalid year");
        }
    }

    private int countWeekdays(int month, int year) {

        int count = 0;
        YearMonth ym = YearMonth.of(year, month);

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            DayOfWeek dow = LocalDate.of(year, month, day).getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    // Calculate Monthly Salary

    @Transactional
    public Payroll calculateSalary(
            Long empId,
            int month,
            int year,
            int totalWorkingDays,
            int presentDays) {

        validatePeriod(month, year);

        if (totalWorkingDays <= 0 ||
                presentDays < 0 ||
                presentDays > totalWorkingDays) {

            throw new IllegalArgumentException(
                    "Invalid attendance details");
        }

        if (payrollRepository
                .findByEmployeeIdAndMonthAndYear(
                        empId, month, year).isPresent()) {

            throw new IllegalArgumentException(
                    "Payroll already calculated for this month");
        }

        SalaryStructureResponse structure =
                getSalaryStructure(empId);

        BigDecimal basic = nz(structure.getBasicSalary());
        BigDecimal hra = nz(structure.getHra());
        BigDecimal allowance = nz(structure.getOtherAllowance());

        BigDecimal pf = nz(structure.getPf());
        BigDecimal esi = nz(structure.getEsi());

        // Gross Salary

        BigDecimal grossSalary = basic
                .add(hra)
                .add(allowance);

        // Per Day Salary

        BigDecimal perDaySalary = grossSalary.divide(
                BigDecimal.valueOf(totalWorkingDays),
                2,
                RoundingMode.HALF_UP
        );

        // Absent Days

        int absentDays = totalWorkingDays - presentDays;

        // Absence Deduction

        BigDecimal absentDeduction = perDaySalary.multiply(
                BigDecimal.valueOf(absentDays)
        );

        // Net Salary

        BigDecimal netSalary = grossSalary
                .subtract(absentDeduction)
                .subtract(pf)
                .subtract(esi);

        if (netSalary.signum() < 0) {
            throw new IllegalArgumentException(
                    "Calculated salary cannot be negative");
        }

        // Save Payroll Record

        Payroll payroll = new Payroll();

        payroll.setEmployeeId(empId);
        payroll.setMonth(month);
        payroll.setYear(year);

        payroll.setTotalWorkingDays(totalWorkingDays);
        payroll.setPresentDays(presentDays);
        payroll.setAbsentDays(absentDays);

        payroll.setGrossSalary(grossSalary);
        payroll.setAbsentDeduction(absentDeduction);

        payroll.setPf(pf);
        payroll.setEsi(esi);

        payroll.setNetSalary(netSalary);

        payroll.setCalculatedAt(LocalDateTime.now());

        return payrollRepository.save(payroll);
    }

    // Get Employee Payroll History

    public List<Payroll> getPayrollHistory(Long employeeId) {

        return payrollRepository.findByEmployeeId(employeeId);
    }
}
