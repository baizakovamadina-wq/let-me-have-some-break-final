package com.letmehaveabreak.notification.event;

import java.time.LocalDate;

public record EmployeeRegisteredEvent(
    Long employeeId,
    String fullName,
    String email,
    String department,
    String position,
    String role,
    LocalDate hireDate,
    Long managerId
) {}

