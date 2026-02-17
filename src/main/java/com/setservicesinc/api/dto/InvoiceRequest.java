package com.setservicesinc.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record InvoiceRequest(
        @NotNull(message = "Work order ID is required")
        Long workOrderId,

        @NotEmpty(message = "At least one line item is required")
        @Valid
        List<InvoiceLineItemRequest> lineItems,

        Double taxRate,

        String notes,

        @NotNull(message = "Due date is required")
        String dueDate
) {}
