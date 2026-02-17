package com.setservicesinc.api.controller;

import com.setservicesinc.api.dto.InvoiceRequest;
import com.setservicesinc.api.dto.InvoiceResponse;
import com.setservicesinc.api.dto.InvoiceUpdateRequest;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<List<InvoiceResponse>> listInvoices(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(invoiceService.getInvoices(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id, user));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<InvoiceResponse> createInvoice(
            @Valid @RequestBody InvoiceRequest request,
            @AuthenticationPrincipal User user) {
        InvoiceResponse response = invoiceService.createInvoice(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<InvoiceResponse> updateInvoice(
            @PathVariable Long id,
            @RequestBody InvoiceUpdateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(invoiceService.updateInvoice(id, request, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<Void> deleteInvoice(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        invoiceService.deleteInvoice(id, user);
        return ResponseEntity.noContent().build();
    }
}
