package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.Company;

import java.time.LocalDateTime;

public record CompanyResponse(
        Long id,
        String name,
        String phone,
        String address,
        String city,
        String state,
        String zip,
        Boolean active,
        LocalDateTime createdAt
) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getPhone(),
                company.getAddress(),
                company.getCity(),
                company.getState(),
                company.getZip(),
                company.getActive(),
                company.getCreatedAt()
        );
    }
}
