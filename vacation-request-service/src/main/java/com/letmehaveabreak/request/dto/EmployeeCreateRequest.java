package com.letmehaveabreak.request.dto;

import com.letmehaveabreak.request.entity.EmployeeRole;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EmployeeCreateRequest(

    @NotBlank String fullName,

    @NotBlank @Email String email,

    @NotBlank String department,

    @NotBlank String position,

    @NotNull EmployeeRole role,

    @NotNull @PastOrPresent LocalDate hireDate,

    Long managerId

) {}
