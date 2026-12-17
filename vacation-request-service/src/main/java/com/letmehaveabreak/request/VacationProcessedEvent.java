package com.letmehaveabreak.request;

import java.time.LocalDate;

public record VacationProcessedEvent(
        Long requestId,
        Long employeeId,
        LocalDate startDate,
        LocalDate endDate,
        int days,
        String status,
        String reason
) {
}