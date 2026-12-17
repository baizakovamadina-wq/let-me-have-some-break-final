package com.letmehaveabreak.calendar.controller;

import com.letmehaveabreak.calendar.entity.*;
import com.letmehaveabreak.calendar.service.CalendarService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService service;

    public CalendarController(CalendarService service) {
        this.service = service;
    }

    @GetMapping("/employees")
    public List<CalendarEmployee> getEmployees() {
        return service.getEmployees();
    }

    @GetMapping("/entries")
    public List<AbsenceEntry> getAll() {
        return service.getAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<AbsenceEntry> getByEmployee(
            @PathVariable Long employeeId) {

        return service.getByEmployee(employeeId);
    }

    @GetMapping("/department/{department}")
    public List<AbsenceEntry> getByDepartment(
            @PathVariable String department) {

        return service.getByDepartment(department);
    }

    @GetMapping("/status/{status}")
    public List<AbsenceEntry> getByStatus(
            @PathVariable String status) {

        return service.getByStatus(status.toUpperCase());
    }

    @GetMapping("/month")
    public Map<String, Object> getMonth(
            @RequestParam int year,
            @RequestParam int month) {

        if (month < 1 || month > 12) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid month"
            );
        }

        YearMonth period = YearMonth.of(year, month);

        LocalDate startDate = period.atDay(1);
        LocalDate endDate = period.atEndOfMonth();

        return Map.of(
                "year", year,
                "month", month,
                "daysInMonth", period.lengthOfMonth(),
                "employees", service.getEmployees(),
                "entries", service.getByPeriod(
                        startDate,
                        endDate
                )
        );
    }

    @GetMapping("/today")
    public List<AbsenceEntry> getToday() {

        LocalDate today = LocalDate.now();

        return service.getByPeriod(today, today)
                .stream()
                .filter(e -> "APPROVED".equals(e.status))
                .toList();
    }
}
