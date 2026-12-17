package com.letmehaveabreak.request;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

// @RestController
@RequestMapping("/api/vacations")
public class VacationRequestController {

    private final VacationRequestService service;

    public VacationRequestController(
            VacationRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VacationRequest createRequest(
            @RequestBody VacationRequest request) {

        return service.createRequest(request);
    }

    @GetMapping
    public List<VacationRequest> getAllRequests() {
        return service.getAllRequests();
    }

    @GetMapping("/{id}")
    public VacationRequest getRequestById(
            @PathVariable Long id) {

        return service.getRequestById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<VacationRequest> getRequestsByEmployee(
            @PathVariable Long employeeId) {

        return service.getRequestsByEmployee(employeeId);
    }

    @GetMapping("/status/{status}")
    public List<VacationRequest> getRequestsByStatus(
            @PathVariable String status) {

        return service.getRequestsByStatus(status.toUpperCase());
    }
}
