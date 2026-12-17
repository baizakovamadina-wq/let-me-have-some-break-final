package com.letmehaveabreak.request.service;

import com.letmehaveabreak.request.dto.EmployeeCreateRequest;
import com.letmehaveabreak.request.entity.Employee;
import com.letmehaveabreak.request.entity.EmployeeRole;
import com.letmehaveabreak.request.repository.EmployeeRepository;
import com.letmehaveabreak.request.event.EmployeeRegisteredEvent;
import com.letmehaveabreak.request.event.EventPublisher;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EventPublisher publisher;

    public EmployeeService(
            EmployeeRepository repository,
            EventPublisher publisher) {

        this.repository = repository;
        this.publisher = publisher;
    }

    public Employee register(EmployeeCreateRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee with this email already exists"
            );
        }

        if (request.role() == EmployeeRole.EMPLOYEE
                && request.managerId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee must have a department head"
            );
        }

        if (request.managerId() != null) {

            Employee manager = getById(request.managerId());

            if (request.role() == EmployeeRole.EMPLOYEE
                    && (manager.getRole() != EmployeeRole.DEPARTMENT_HEAD
                    || !manager.getDepartment().equalsIgnoreCase(
                            request.department()))) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Manager must be the head of the same department"
                );
            }
        }

        Employee employee = new Employee();

        employee.setFullName(request.fullName());
        employee.setEmail(email);
        employee.setDepartment(request.department());
        employee.setPosition(request.position());
        employee.setRole(request.role());
        employee.setHireDate(request.hireDate());
        employee.setManagerId(request.managerId());

        Employee saved = repository.save(employee);

        EmployeeRegisteredEvent event =
                new EmployeeRegisteredEvent(
                        saved.getId(),
                        saved.getFullName(),
                        saved.getEmail(),
                        saved.getDepartment(),
                        saved.getPosition(),
                        saved.getRole().name(),
                        saved.getHireDate(),
                        saved.getManagerId()
                );

        publisher.publish(
                "employee-registered",
                saved.getId().toString(),
                event
        );

        return saved;
    }

    public List<Employee> getAll() {
        return repository.findAll();
    }

    public Employee getById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee not found"
                        )
                );
    }

    public List<Employee> getByDepartment(String department) {
        return repository.findByDepartment(department);
    }

    public List<Employee> getByRole(EmployeeRole role) {
        return repository.findByRole(role);
    }
}
