package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.InvoiceLineItem;

public record InvoiceLineItemResponse(
        Long id,
        Long invoiceId,
        String description,
        Integer quantity,
        Long unitPrice,
        Long total
) {
    public static InvoiceLineItemResponse from(InvoiceLineItem item) {
        return new InvoiceLineItemResponse(
                item.getId(),
                item.getInvoice().getId(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice().movePointRight(2).longValue(),
                item.getTotal().movePointRight(2).longValue()
        );
    }
}
