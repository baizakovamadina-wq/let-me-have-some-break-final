package com.letmehaveabreak.request.controller;

import com.letmehaveabreak.request.dto.EmployeeCreateRequest;
import com.letmehaveabreak.request.entity.Employee;
import com.letmehaveabreak.request.entity.EmployeeRole;
import com.letmehaveabreak.request.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee register(
            @Valid @RequestBody EmployeeCreateRequest request) {

        return service.register(request);
    }

    @GetMapping
    public List<Employee> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Employee getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/department/{department}")
    public List<Employee> getByDepartment(
            @PathVariable String department) {

        return service.getByDepartment(department);
    }

    @GetMapping("/role/{role}")
    public List<Employee> getByRole(
            @PathVariable EmployeeRole role) {

        return service.getByRole(role);
    }
}
