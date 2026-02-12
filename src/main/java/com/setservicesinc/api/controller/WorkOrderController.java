package com.setservicesinc.api.controller;

import com.setservicesinc.api.dto.WorkOrderRequest;
import com.setservicesinc.api.dto.WorkOrderResponse;
import com.setservicesinc.api.dto.WorkOrderUpdateRequest;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.service.WorkOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @GetMapping
    public ResponseEntity<List<WorkOrderResponse>> listWorkOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workOrderService.getWorkOrders(user));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<WorkOrderResponse> createWorkOrder(
            @Valid @RequestBody WorkOrderRequest request,
            @AuthenticationPrincipal User user) {
        WorkOrderResponse response = workOrderService.createWorkOrder(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderResponse> getWorkOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workOrderService.getWorkOrderById(id, user));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
    public ResponseEntity<WorkOrderResponse> updateWorkOrder(
            @PathVariable Long id,
            @RequestBody WorkOrderUpdateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(workOrderService.updateWorkOrder(id, request, user));
    }
}
