package com.letmehaveabreak.notification.event;

import java.time.LocalDate;

public record VacationEvent(
    Long requestId,
    Long employeeId,
    String employeeName,
    String department,
    LocalDate startDate,
    LocalDate endDate,
    int days,
    String status,
    Long currentApproverId,
    String reason
) {}

