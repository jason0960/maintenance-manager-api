package com.setservicesinc.api.service;

import com.setservicesinc.api.dto.*;
import com.setservicesinc.api.exception.BadRequestException;
import com.setservicesinc.api.exception.ResourceNotFoundException;
import com.setservicesinc.api.model.*;
import com.setservicesinc.api.model.enums.InvoiceStatus;
import com.setservicesinc.api.model.enums.Role;
import com.setservicesinc.api.model.enums.WorkOrderStatus;
import com.setservicesinc.api.repository.InvoiceRepository;
import com.setservicesinc.api.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final WorkOrderRepository workOrderRepository;

    /**
     * List invoices visible to the current user (scoped by role).
     */
    public List<InvoiceResponse> getInvoices(User user) {
        List<Invoice> invoices;

        switch (user.getRole()) {
            case ADMIN -> invoices = invoiceRepository.findByCompanyId(user.getCompany().getId());
            case PROPERTY_MANAGER -> invoices = invoiceRepository.findByWorkOrder_Property_ManagerId(user.getId());
            default -> throw new BadRequestException("Techs cannot view invoices");
        }

        return invoices.stream().map(InvoiceResponse::from).toList();
    }

    /**
     * Get a single invoice by ID with access control.
     */
    public InvoiceResponse getInvoiceById(Long id, User user) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));

        verifyAccess(invoice, user);

        return InvoiceResponse.from(invoice);
    }

    /**
     * Create a new invoice from a completed work order.
     */
    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request, User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins or property managers can create invoices");
        }

        WorkOrder workOrder = workOrderRepository.findById(request.workOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("WorkOrder", request.workOrderId()));

        // Must belong to same company
        if (!workOrder.getProperty().getCompany().getId().equals(user.getCompany().getId())) {
            throw new BadRequestException("Work order does not belong to your company");
        }

        // Property managers can only invoice their own properties
        if (user.getRole() == Role.PROPERTY_MANAGER
                && !workOrder.getProperty().getManager().getId().equals(user.getId())) {
            throw new BadRequestException("You do not manage this property");
        }

        // Work order must be completed
        if (workOrder.getStatus() != WorkOrderStatus.COMPLETED) {
            throw new BadRequestException("Can only create invoices for completed work orders");
        }

        // Check for duplicate invoice on same work order
        if (invoiceRepository.findByWorkOrderId(workOrder.getId()).isPresent()) {
            throw new BadRequestException("An invoice already exists for this work order");
        }

        // Generate invoice number
        String invoiceNumber = generateInvoiceNumber();

        BigDecimal taxRate = request.taxRate() != null
                ? BigDecimal.valueOf(request.taxRate())
                : BigDecimal.ZERO;

        LocalDate dueDate = LocalDate.parse(request.dueDate());

        Invoice invoice = Invoice.builder()
                .invoiceNumber(invoiceNumber)
                .workOrder(workOrder)
                .company(user.getCompany())
                .createdBy(user)
                .status(InvoiceStatus.DRAFT)
                .taxRate(taxRate)
                .notes(request.notes())
                .dueDate(dueDate)
                .build();

        // Add line items
        for (InvoiceLineItemRequest liReq : request.lineItems()) {
            InvoiceLineItem item = InvoiceLineItem.builder()
                    .invoice(invoice)
                    .description(liReq.description())
                    .quantity(liReq.quantity())
                    .unitPrice(centsToDecimal(liReq.unitPrice()))
                    .total(centsToDecimal(liReq.unitPrice()).multiply(BigDecimal.valueOf(liReq.quantity())))
                    .build();
            invoice.getLineItems().add(item);
        }

        invoice.recalculate();
        invoice = invoiceRepository.save(invoice);
        return InvoiceResponse.from(invoice);
    }

    /**
     * Update an existing invoice (status, notes, due date, tax rate, line items).
     */
    @Transactional
    public InvoiceResponse updateInvoice(Long id, InvoiceUpdateRequest request, User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins or property managers can update invoices");
        }

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));

        verifyAccess(invoice, user);

        if (request.status() != null) {
            invoice.setStatus(request.status());
            if (request.status() == InvoiceStatus.PAID && invoice.getPaidAt() == null) {
                invoice.setPaidAt(LocalDateTime.now());
            }
        }

        if (request.notes() != null) {
            invoice.setNotes(request.notes());
        }

        if (request.dueDate() != null) {
            invoice.setDueDate(LocalDate.parse(request.dueDate()));
        }

        if (request.taxRate() != null) {
            invoice.setTaxRate(BigDecimal.valueOf(request.taxRate()));
        }

        if (request.lineItems() != null) {
            invoice.getLineItems().clear();
            for (InvoiceLineItemRequest liReq : request.lineItems()) {
                InvoiceLineItem item = InvoiceLineItem.builder()
                        .invoice(invoice)
                        .description(liReq.description())
                        .quantity(liReq.quantity())
                        .unitPrice(centsToDecimal(liReq.unitPrice()))
                        .total(centsToDecimal(liReq.unitPrice()).multiply(BigDecimal.valueOf(liReq.quantity())))
                        .build();
                invoice.getLineItems().add(item);
            }
        }

        invoice.recalculate();
        invoice = invoiceRepository.save(invoice);
        return InvoiceResponse.from(invoice);
    }

    /**
     * Delete an invoice (only DRAFT invoices can be deleted).
     */
    @Transactional
    public void deleteInvoice(Long id, User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins or property managers can delete invoices");
        }

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));

        verifyAccess(invoice, user);

        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new BadRequestException("Only draft invoices can be deleted");
        }

        invoiceRepository.delete(invoice);
    }

    // ==================== HELPERS ====================

    private void verifyAccess(Invoice invoice, User user) {
        if (!invoice.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Invoice", invoice.getId());
        }

        if (user.getRole() == Role.PROPERTY_MANAGER
                && !invoice.getWorkOrder().getProperty().getManager().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Invoice", invoice.getId());
        }

        if (user.getRole() == Role.TECH) {
            throw new BadRequestException("Techs cannot access invoices");
        }
    }

    private String generateInvoiceNumber() {
        return invoiceRepository.findTopByOrderByIdDesc()
                .map(last -> {
                    String num = last.getInvoiceNumber().replace("INV-", "");
                    int next = Integer.parseInt(num) + 1;
                    return String.format("INV-%05d", next);
                })
                .orElse("INV-00001");
    }

    private BigDecimal centsToDecimal(Long cents) {
        return BigDecimal.valueOf(cents).movePointLeft(2);
    }
}
