package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.Invoice;
import com.setservicesinc.api.model.enums.InvoiceStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InvoiceResponse(
        Long id,
        String invoiceNumber,
        Long workOrderId,
        String workOrderTitle,
        Long propertyId,
        String propertyName,
        String unitNumber,
        Long companyId,
        String companyName,
        Long createdById,
        String createdByName,
        InvoiceStatus status,
        Long subtotal,
        Double taxRate,
        Long taxAmount,
        Long total,
        String notes,
        String dueDate,
        LocalDateTime paidAt,
        List<InvoiceLineItemResponse> lineItems,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static InvoiceResponse from(Invoice inv) {
        return new InvoiceResponse(
                inv.getId(),
                inv.getInvoiceNumber(),
                inv.getWorkOrder().getId(),
                inv.getWorkOrder().getTitle(),
                inv.getWorkOrder().getProperty().getId(),
                inv.getWorkOrder().getProperty().getName(),
                inv.getWorkOrder().getUnit().getUnitNumber(),
                inv.getCompany().getId(),
                inv.getCompany().getName(),
                inv.getCreatedBy().getId(),
                inv.getCreatedBy().getFirstName() + " " + inv.getCreatedBy().getLastName(),
                inv.getStatus(),
                inv.getSubtotal().movePointRight(2).longValue(),
                inv.getTaxRate().doubleValue(),
                inv.getTaxAmount().movePointRight(2).longValue(),
                inv.getTotal().movePointRight(2).longValue(),
                inv.getNotes(),
                inv.getDueDate().toString(),
                inv.getPaidAt(),
                inv.getLineItems().stream().map(InvoiceLineItemResponse::from).toList(),
                inv.getCreatedAt(),
                inv.getUpdatedAt()
        );
    }
}
