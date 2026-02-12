package com.setservicesinc.api.dto;

import com.setservicesinc.api.model.User;
import com.setservicesinc.api.model.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        Role role,
        String firstName,
        String lastName,
        String phone,
        Long companyId,
        String companyName,
        Boolean enabled,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getCompany().getId(),
                user.getCompany().getName(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
}
