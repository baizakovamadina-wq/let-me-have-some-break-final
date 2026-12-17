package com.letmehaveabreak.request;

import java.time.LocalDate;

public record VacationRequestedEvent(
        Long requestId,
        Long employeeId,
        LocalDate startDate,
        LocalDate endDate,
        int days
) {
}