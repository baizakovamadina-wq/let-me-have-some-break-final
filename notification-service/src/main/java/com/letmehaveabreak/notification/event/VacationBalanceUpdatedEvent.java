package com.letmehaveabreak.notification.event;

public record VacationBalanceUpdatedEvent(
    Long requestId,
    Long employeeId,
    String action,
    int days,
    int accruedDays,
    int usedDays,
    int reservedDays,
    int availableDays
) {}

