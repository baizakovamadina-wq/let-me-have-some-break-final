package com.letmehaveabreak.request.dto;

import jakarta.validation.constraints.*;

public record ApprovalRequest(

    @NotNull @Positive Long approverId,

    @NotNull Boolean approved,

    @Size(max = 1000) String comment

) {}
