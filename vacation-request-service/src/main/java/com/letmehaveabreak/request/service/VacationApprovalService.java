package com.letmehaveabreak.request.service;

import com.letmehaveabreak.request.dto.*;
import com.letmehaveabreak.request.entity.*;
import com.letmehaveabreak.request.repository.*;
import com.letmehaveabreak.request.event.*;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VacationApprovalService {

    private final VacationApplicationRepository repository;
    private final ApprovalHistoryRepository historyRepository;
    private final EmployeeRepository employeeRepository;
    private final EventPublisher publisher;

    public VacationApprovalService(
            VacationApplicationRepository repository,
            ApprovalHistoryRepository historyRepository,
            EmployeeRepository employeeRepository,
            EventPublisher publisher) {

        this.repository = repository;
        this.historyRepository = historyRepository;
        this.employeeRepository = employeeRepository;
        this.publisher = publisher;
    }

    public synchronized VacationApplication create(
            VacationCreateRequest request) {

        Employee employee = findEmployee(request.employeeId());

        VacationApplication vacation = new VacationApplication();

        vacation.employeeId = employee.getId();
        vacation.employeeName = employee.getFullName();
        vacation.department = employee.getDepartment();
        vacation.startDate = request.startDate();
        vacation.days = request.days();
        vacation.reason = request.reason();
        vacation.status = VacationStatus.PENDING;
        vacation.managerId = employee.getManagerId();

        switch (employee.getRole()) {

            case EMPLOYEE -> {
                vacation.currentApproverId = employee.getManagerId();
                vacation.finalApproverId = findRole(EmployeeRole.CEO);
            }

            case DEPARTMENT_HEAD, CEO -> {
                vacation.finalApproverId = findRole(EmployeeRole.FOUNDER);
                vacation.currentApproverId = vacation.finalApproverId;
            }

            case HR -> {
                vacation.finalApproverId = findRole(EmployeeRole.CEO);
                vacation.currentApproverId = vacation.finalApproverId;
            }

            case FOUNDER -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Founder vacation is outside this approval workflow"
            );
        }

        VacationApplication saved = repository.save(vacation);

        publish("vacation-requested", saved);

        return saved;
    }

    public synchronized VacationApplication decide(
            Long requestId,
            ApprovalRequest request) {

        VacationApplication vacation = getById(requestId);

        if (vacation.status == VacationStatus.APPROVED
                || vacation.status == VacationStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vacation request is already closed"
            );
        }

        if (!vacation.balanceChecked
                || !vacation.balanceReserved) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vacation balance is not confirmed yet"
            );
        }

        Employee approver = findEmployee(request.approverId());

        if (!approver.getId().equals(vacation.currentApproverId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not the assigned approver"
            );
        }

        VacationStatus previousStatus = vacation.status;

        if (!request.approved()) {

            vacation.status = VacationStatus.REJECTED;
            vacation.rejectionReason = request.comment();
            vacation.currentApproverId = null;

        } else if (approver.getId().equals(vacation.finalApproverId)) {

            vacation.status = VacationStatus.APPROVED;
            vacation.currentApproverId = null;

        } else {

            vacation.status = VacationStatus.MANAGER_APPROVED;
            vacation.currentApproverId = vacation.finalApproverId;
        }

        VacationApplication saved = repository.save(vacation);

        ApprovalHistory history = new ApprovalHistory();

        history.requestId = saved.id;
        history.approverId = approver.getId();
        history.approverName = approver.getFullName();
        history.approverRole = approver.getRole().name();
        history.action = request.approved() ? "APPROVE" : "REJECT";
        history.previousStatus = previousStatus.name();
        history.newStatus = saved.status.name();
        history.comment = request.comment();

        historyRepository.save(history);

        publish("vacation-status-changed", saved);

        if (saved.status == VacationStatus.APPROVED) {
            publish("vacation-approved", saved);
        }

        if (saved.status == VacationStatus.REJECTED) {
            publish("vacation-rejected", saved);
        }

        return saved;
    }

    public void publish(
            String topic,
            VacationApplication vacation) {

        VacationEvent event = new VacationEvent(
                vacation.id,
                vacation.employeeId,
                vacation.employeeName,
                vacation.department,
                vacation.startDate,
                vacation.endDate,
                vacation.days,
                vacation.status.name(),
                vacation.currentApproverId,
                vacation.status == VacationStatus.REJECTED
                        ? vacation.rejectionReason
                        : vacation.reason
        );

        publisher.publish(
                topic,
                vacation.employeeId.toString(),
                event
        );
    }

    public VacationApplication getById(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vacation request not found"
                ));
    }

    public List<VacationApplication> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public List<VacationApplication> getByEmployee(Long employeeId) {
        return repository.findByEmployeeId(employeeId);
    }

    public List<VacationApplication> getPendingApprovals(Long approverId) {

        return repository.findByCurrentApproverId(approverId)
                .stream()
                .filter(v -> v.balanceChecked && v.balanceReserved)
                .toList();
    }

    public List<ApprovalHistory> getHistory(Long requestId) {
        return historyRepository
                .findByRequestIdOrderByCreatedAtAsc(requestId);
    }

    private Employee findEmployee(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee not found"
                ));
    }

    private Long findRole(EmployeeRole role) {

        return employeeRepository.findByRole(role)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Required approver is not registered"
                ))
                .getId();
    }
}
