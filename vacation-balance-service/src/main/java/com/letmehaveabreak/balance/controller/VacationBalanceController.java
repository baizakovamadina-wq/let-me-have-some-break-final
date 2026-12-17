package com.letmehaveabreak.balance.controller;

import com.letmehaveabreak.balance.entity.*;
import com.letmehaveabreak.balance.service.*;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/balances")
public class VacationBalanceController {

    private final VacationBalanceService service;
    private final KazakhstanHolidayService holidays;

    public VacationBalanceController(
            VacationBalanceService service,
            KazakhstanHolidayService holidays) {

        this.service = service;
        this.holidays = holidays;
    }

    @GetMapping
    public List<VacationBalance> getAll() {
        return service.getAllBalances();
    }

    @GetMapping("/{employeeId}")
    public VacationBalance getBalance(
            @PathVariable Long employeeId) {

        return service.getBalance(employeeId);
    }

    @GetMapping("/{employeeId}/reservations")
    public List<VacationReservation> getReservations(
            @PathVariable Long employeeId) {

        return service.getReservations(employeeId);
    }

    @GetMapping("/{employeeId}/transactions")
    public List<BalanceTransaction> getTransactions(
            @PathVariable Long employeeId) {

        return service.getTransactions(employeeId);
    }

    @GetMapping("/calculate")
    public Map<String, Object> calculate(
            @RequestParam LocalDate startDate,
            @RequestParam int days) {

        if (days < 1 || days > 365) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "Days must be between 1 and 365"
            );
        }

        LocalDate endDate =
                holidays.calculateEndDate(startDate, days);

        return Map.of(
                "startDate", startDate,
                "endDate", endDate,
                "vacationDays", days,
                "calendarDays",
                java.time.temporal.ChronoUnit.DAYS.between(
                        startDate, endDate
                ) + 1
        );
    }
}
