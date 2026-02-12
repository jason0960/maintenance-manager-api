package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.Property;

import java.time.LocalDateTime;
import java.util.List;

public record PropertyResponse(
        Long id,
        String name,
        String address,
        String city,
        String state,
        String zip,
        Long managerId,
        Long companyId,
        List<UnitResponse> units,
        LocalDateTime createdAt
) {
    public static PropertyResponse from(Property property) {
        List<UnitResponse> unitResponses = property.getUnits() != null
                ? property.getUnits().stream().map(UnitResponse::from).toList()
                : List.of();

        return new PropertyResponse(
                property.getId(),
                property.getName(),
                property.getAddress(),
                property.getCity(),
                property.getState(),
                property.getZip(),
                property.getManager().getId(),
                property.getCompany().getId(),
                unitResponses,
                property.getCreatedAt()
        );
    }

    public static PropertyResponse fromWithoutUnits(Property property) {
        return new PropertyResponse(
                property.getId(),
                property.getName(),
                property.getAddress(),
                property.getCity(),
                property.getState(),
                property.getZip(),
                property.getManager().getId(),
                property.getCompany().getId(),
                List.of(),
                property.getCreatedAt()
        );
    }
}
