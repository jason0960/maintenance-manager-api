package com.setservicesinc.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UnitRequest(
        @NotBlank(message = "Unit number is required")
        String unitNumber
) {}
