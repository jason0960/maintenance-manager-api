package com.setservicesinc.api.controller;

import com.setservicesinc.api.dto.*;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'PROPERTY_MANAGER')")
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping
    public ResponseEntity<List<PropertyResponse>> listProperties(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(propertyService.getProperties(user));
    }

    @PostMapping
    public ResponseEntity<PropertyResponse> createProperty(
            @Valid @RequestBody PropertyRequest request,
            @AuthenticationPrincipal User user) {
        PropertyResponse response = propertyService.createProperty(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getProperty(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(propertyService.getPropertyById(id, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PropertyResponse> updateProperty(
            @PathVariable Long id,
            @Valid @RequestBody PropertyRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(propertyService.updateProperty(id, request, user));
    }

    @PostMapping("/{id}/units")
    public ResponseEntity<UnitResponse> addUnit(
            @PathVariable Long id,
            @Valid @RequestBody UnitRequest request,
            @AuthenticationPrincipal User user) {
        UnitResponse response = propertyService.addUnit(id, request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
