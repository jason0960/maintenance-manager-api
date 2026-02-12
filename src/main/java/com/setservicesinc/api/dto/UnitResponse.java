package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.Unit;

import java.time.LocalDateTime;

public record UnitResponse(
        Long id,
        Long propertyId,
        String unitNumber,
        LocalDateTime createdAt
) {
    public static UnitResponse from(Unit unit) {
        return new UnitResponse(
                unit.getId(),
                unit.getProperty().getId(),
                unit.getUnitNumber(),
                unit.getCreatedAt()
        );
    }
}
