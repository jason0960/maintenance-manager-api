package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.enums.WorkOrderStatus;

public record WorkOrderUpdateRequest(
        WorkOrderStatus status,
        Long assignedToId
) {}
