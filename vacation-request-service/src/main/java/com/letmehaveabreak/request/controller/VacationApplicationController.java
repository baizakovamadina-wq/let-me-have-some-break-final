package com.letmehaveabreak.request.controller;

import com.letmehaveabreak.request.dto.*;
import com.letmehaveabreak.request.entity.*;
import com.letmehaveabreak.request.service.VacationApprovalService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class VacationApplicationController {

    private final VacationApprovalService service;

    public VacationApplicationController(
            VacationApprovalService service) {

        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VacationApplication create(
            @Valid @RequestBody VacationCreateRequest request) {

        return service.create(request);
    }

    @GetMapping
    public List<VacationApplication> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public VacationApplication getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<VacationApplication> getByEmployee(
            @PathVariable Long employeeId) {

        return service.getByEmployee(employeeId);
    }

    @GetMapping("/approver/{approverId}")
    public List<VacationApplication> getPendingApprovals(
            @PathVariable Long approverId) {

        return service.getPendingApprovals(approverId);
    }

    @PostMapping("/{id}/decision")
    public VacationApplication decide(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {

        return service.decide(id, request);
    }

    @GetMapping("/{id}/history")
    public List<ApprovalHistory> getHistory(
            @PathVariable Long id) {

        return service.getHistory(id);
    }
}
