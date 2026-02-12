package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.enums.Priority;
import com.setservicesinc.api.model.enums.WorkOrderCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkOrderRequest(
        @NotNull(message = "Property ID is required")
        Long propertyId,

        @NotNull(message = "Unit ID is required")
        Long unitId,

        @NotBlank(message = "Title is required")
        String title,

        String description,

        @NotNull(message = "Category is required")
        WorkOrderCategory category,

        @NotNull(message = "Priority is required")
        Priority priority
) {}
