package com.setservicesinc.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CompanyRequest(
        @NotBlank(message = "Company name is required")
        String name,

        String phone,

        String address,

        String city,

        String state,

        String zip
) {}
