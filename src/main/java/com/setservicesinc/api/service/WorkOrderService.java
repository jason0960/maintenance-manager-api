package com.setservicesinc.api.service;

import com.setservicesinc.api.dto.WorkOrderRequest;
import com.setservicesinc.api.dto.WorkOrderResponse;
import com.setservicesinc.api.dto.WorkOrderUpdateRequest;
import com.setservicesinc.api.exception.BadRequestException;
import com.setservicesinc.api.exception.ResourceNotFoundException;
import com.setservicesinc.api.model.*;
import com.setservicesinc.api.model.enums.Role;
import com.setservicesinc.api.model.enums.WorkOrderStatus;
import com.setservicesinc.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final PropertyRepository propertyRepository;
    private final UnitRepository unitRepository;
    private final UserRepository userRepository;

    public List<WorkOrderResponse> getWorkOrders(User user) {
        List<WorkOrder> orders;

        switch (user.getRole()) {
            case ADMIN -> orders = workOrderRepository.findByProperty_CompanyId(user.getCompany().getId());
            case PROPERTY_MANAGER -> orders = workOrderRepository.findByProperty_ManagerId(user.getId());
            case TECH -> orders = workOrderRepository.findByAssignedToId(user.getId());
            default -> throw new BadRequestException("Invalid role");
        }

        return orders.stream().map(WorkOrderResponse::from).toList();
    }

    @Transactional
    public WorkOrderResponse createWorkOrder(WorkOrderRequest request, User submitter) {
        if (submitter.getRole() != Role.PROPERTY_MANAGER && submitter.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only property managers or admins can create work orders");
        }

        Property property = propertyRepository.findById(request.propertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", request.propertyId()));

        // Property managers can only submit for their own properties
        if (submitter.getRole() == Role.PROPERTY_MANAGER
                && !property.getManager().getId().equals(submitter.getId())) {
            throw new BadRequestException("You do not manage this property");
        }

        // Verify property belongs to submitter's company
        if (!property.getCompany().getId().equals(submitter.getCompany().getId())) {
            throw new BadRequestException("Property does not belong to your company");
        }

        Unit unit = unitRepository.findById(request.unitId())
                .orElseThrow(() -> new ResourceNotFoundException("Unit", request.unitId()));

        if (!unit.getProperty().getId().equals(property.getId())) {
            throw new BadRequestException("Unit does not belong to this property");
        }

        WorkOrder workOrder = WorkOrder.builder()
                .submittedBy(submitter)
                .unit(unit)
                .property(property)
                .title(request.title().trim())
                .description(request.description())
                .category(request.category())
                .priority(request.priority())
                .status(WorkOrderStatus.SUBMITTED)
                .build();

        workOrder = workOrderRepository.save(workOrder);
        return WorkOrderResponse.from(workOrder);
    }

    public WorkOrderResponse getWorkOrderById(Long id, User user) {
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WorkOrder", id));

        // Must belong to same company
        if (!workOrder.getProperty().getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("WorkOrder", id);
        }

        // Verify access based on role
        switch (user.getRole()) {
            case ADMIN -> { /* company-scoped access already verified */ }
            case PROPERTY_MANAGER -> {
                if (!workOrder.getProperty().getManager().getId().equals(user.getId())) {
                    throw new ResourceNotFoundException("WorkOrder", id);
                }
            }
            case TECH -> {
                if (workOrder.getAssignedTo() == null ||
                        !workOrder.getAssignedTo().getId().equals(user.getId())) {
                    throw new ResourceNotFoundException("WorkOrder", id);
                }
            }
        }

        return WorkOrderResponse.from(workOrder);
    }

    @Transactional
    public WorkOrderResponse updateWorkOrder(Long id, WorkOrderUpdateRequest request, User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins or property managers can update work orders");
        }

        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WorkOrder", id));

        // Must belong to same company
        if (!workOrder.getProperty().getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("WorkOrder", id);
        }

        // Property managers can only update their own properties' work orders
        if (user.getRole() == Role.PROPERTY_MANAGER
                && !workOrder.getProperty().getManager().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("WorkOrder", id);
        }

        if (request.status() != null) {
            workOrder.setStatus(request.status());
        }

        if (request.assignedToId() != null) {
            User tech = userRepository.findById(request.assignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.assignedToId()));

            if (tech.getRole() != Role.TECH) {
                throw new BadRequestException("Can only assign work orders to techs");
            }

            if (!tech.getCompany().getId().equals(user.getCompany().getId())) {
                throw new BadRequestException("Tech does not belong to your company");
            }

            workOrder.setAssignedTo(tech);

            // Auto-set status to ASSIGNED if still SUBMITTED
            if (workOrder.getStatus() == WorkOrderStatus.SUBMITTED) {
                workOrder.setStatus(WorkOrderStatus.ASSIGNED);
            }
        }

        workOrder = workOrderRepository.save(workOrder);
        return WorkOrderResponse.from(workOrder);
    }
}
