package com.letmehaveabreak.balance.event;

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
