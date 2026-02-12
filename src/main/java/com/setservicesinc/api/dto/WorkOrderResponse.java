package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.WorkOrder;
import com.setservicesinc.api.model.enums.Priority;
import com.setservicesinc.api.model.enums.WorkOrderCategory;
import com.setservicesinc.api.model.enums.WorkOrderStatus;

import java.time.LocalDateTime;

public record WorkOrderResponse(
        Long id,
        Long submittedById,
        String submittedByName,
        Long unitId,
        String unitNumber,
        Long propertyId,
        String propertyName,
        String title,
        String description,
        WorkOrderCategory category,
        Priority priority,
        WorkOrderStatus status,
        Long assignedToId,
        String assignedToName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WorkOrderResponse from(WorkOrder wo) {
        return new WorkOrderResponse(
                wo.getId(),
                wo.getSubmittedBy().getId(),
                wo.getSubmittedBy().getFirstName() + " " + wo.getSubmittedBy().getLastName(),
                wo.getUnit().getId(),
                wo.getUnit().getUnitNumber(),
                wo.getProperty().getId(),
                wo.getProperty().getName(),
                wo.getTitle(),
                wo.getDescription(),
                wo.getCategory(),
                wo.getPriority(),
                wo.getStatus(),
                wo.getAssignedTo() != null ? wo.getAssignedTo().getId() : null,
                wo.getAssignedTo() != null
                        ? wo.getAssignedTo().getFirstName() + " " + wo.getAssignedTo().getLastName()
                        : null,
                wo.getCreatedAt(),
                wo.getUpdatedAt()
        );
    }
}
