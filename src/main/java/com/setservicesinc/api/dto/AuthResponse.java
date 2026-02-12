package com.setservicesinc.api.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {}
