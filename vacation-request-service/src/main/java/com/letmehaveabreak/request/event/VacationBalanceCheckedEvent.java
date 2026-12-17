package com.letmehaveabreak.request.event;

import java.time.LocalDate;

public record VacationBalanceCheckedEvent(
    Long requestId,
    Long employeeId,
    boolean accepted,
    LocalDate endDate,
    int days,
    int availableDays,
    String reason
) {}
