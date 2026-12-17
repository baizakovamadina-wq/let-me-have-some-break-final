package com.letmehaveabreak.request.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record VacationCreateRequest(

    @NotNull @Positive Long employeeId,

    @NotNull @FutureOrPresent LocalDate startDate,

    @Min(1) @Max(365) int days,

    @Size(max = 1000) String reason

) {}
