package com.letmehaveabreak.calendar.service;

import com.letmehaveabreak.calendar.entity.*;
import com.letmehaveabreak.calendar.repository.*;
import com.letmehaveabreak.calendar.event.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CalendarService {

    private final CalendarEmployeeRepository employees;
    private final AbsenceEntryRepository entries;

    public CalendarService(
            CalendarEmployeeRepository employees,
            AbsenceEntryRepository entries) {

        this.employees = employees;
        this.entries = entries;
    }

    @Transactional
    public synchronized void registerEmployee(
            EmployeeRegisteredEvent event) {

        CalendarEmployee employee = employees
                .findById(event.employeeId())
                .orElseGet(CalendarEmployee::new);

        employee.employeeId = event.employeeId();
        employee.fullName = event.fullName();
        employee.department = event.department();
        employee.position = event.position();
        employee.role = event.role();
        employee.hireDate = event.hireDate();
        employee.managerId = event.managerId();

        employees.save(employee);
    }

    @Transactional
    public synchronized void updateVacation(
            VacationEvent event) {

        AbsenceEntry entry = entries
                .findById(event.requestId())
                .orElseGet(AbsenceEntry::new);

        if (entry.status != null &&
                statusRank(entry.status) > statusRank(event.status())) {
            return;
        }

        if ("APPROVED".equals(entry.status)
                || "REJECTED".equals(entry.status)) {
            return;
        }

        entry.requestId = event.requestId();
        entry.employeeId = event.employeeId();
        entry.employeeName = event.employeeName();
        entry.department = event.department();
        entry.startDate = event.startDate();

        if (event.endDate() != null) {
            entry.endDate = event.endDate();
        } else if (entry.endDate == null) {
            entry.endDate = event.startDate()
                    .plusDays(event.days() - 1L);
        }

        entry.days = event.days();
        entry.status = event.status();
        entry.reason = event.reason();

        entries.save(entry);
    }

    private int statusRank(String status) {

        if (status == null) {
            return 0;
        }

        return switch (status) {
            case "PENDING" -> 1;
            case "MANAGER_APPROVED" -> 2;
            case "APPROVED", "REJECTED" -> 3;
            default -> 0;
        };
    }

    public List<CalendarEmployee> getEmployees() {
        return employees.findAllByOrderByFullNameAsc();
    }

    public List<AbsenceEntry> getAll() {
        return entries.findAll();
    }

    public List<AbsenceEntry> getByPeriod(
            LocalDate startDate,
            LocalDate endDate) {

        return entries.findByPeriod(startDate, endDate);
    }

    public List<AbsenceEntry> getByEmployee(Long employeeId) {
        return entries.findByEmployeeId(employeeId);
    }

    public List<AbsenceEntry> getByDepartment(String department) {
        return entries.findByDepartment(department);
    }

    public List<AbsenceEntry> getByStatus(String status) {
        return entries.findByStatus(status);
    }
}
