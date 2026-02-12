package com.setservicesinc.api.controller;

import com.setservicesinc.api.dto.UserResponse;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.model.enums.Role;
import com.setservicesinc.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @RequestParam Role role,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.getUsersByRole(role, user));
    }
}
