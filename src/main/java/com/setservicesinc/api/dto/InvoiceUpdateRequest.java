package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.enums.InvoiceStatus;

import java.util.List;

public record InvoiceUpdateRequest(
        InvoiceStatus status,
        String notes,
        String dueDate,
        Double taxRate,
        List<InvoiceLineItemRequest> lineItems
) {}
