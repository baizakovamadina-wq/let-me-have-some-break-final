package com.letmehaveabreak.request.repository;

import com.letmehaveabreak.request.entity.Employee;
import com.letmehaveabreak.request.entity.EmployeeRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Employee> findByDepartment(String department);

    List<Employee> findByRole(EmployeeRole role);

    List<Employee> findByManagerId(Long managerId);
}
