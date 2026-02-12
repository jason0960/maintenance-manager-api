package com.setservicesinc.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PropertyRequest(
        @NotBlank(message = "Property name is required")
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "State is required")
        String state,

        @NotBlank(message = "ZIP code is required")
        String zip
) {}
