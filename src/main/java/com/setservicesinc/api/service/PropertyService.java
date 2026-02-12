package com.setservicesinc.api.service;

import com.setservicesinc.api.dto.*;
import com.setservicesinc.api.exception.ResourceNotFoundException;
import com.setservicesinc.api.model.*;
import com.setservicesinc.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UnitRepository unitRepository;

    public List<PropertyResponse> getProperties(User user) {
        switch (user.getRole()) {
            case ADMIN -> {
                return propertyRepository.findByCompanyId(user.getCompany().getId())
                        .stream()
                        .map(PropertyResponse::fromWithoutUnits)
                        .toList();
            }
            case PROPERTY_MANAGER -> {
                return propertyRepository.findByManagerId(user.getId())
                        .stream()
                        .map(PropertyResponse::fromWithoutUnits)
                        .toList();
            }
            default -> throw new com.setservicesinc.api.exception.BadRequestException("Access denied");
        }
    }

    @Transactional
    public PropertyResponse createProperty(PropertyRequest request, User manager) {
        Property property = Property.builder()
                .name(request.name().trim())
                .address(request.address().trim())
                .city(request.city().trim())
                .state(request.state().trim())
                .zip(request.zip().trim())
                .manager(manager)
                .company(manager.getCompany())
                .build();

        property = propertyRepository.save(property);
        return PropertyResponse.from(property);
    }

    public PropertyResponse getPropertyById(Long id, User user) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id));

        // Must belong to same company
        if (!property.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Property", id);
        }

        // PROPERTY_MANAGER can only see their own assigned properties
        if (user.getRole() == com.setservicesinc.api.model.enums.Role.PROPERTY_MANAGER
                && !property.getManager().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Property", id);
        }

        return PropertyResponse.from(property);
    }

    @Transactional
    public PropertyResponse updateProperty(Long id, PropertyRequest request, User user) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id));

        if (!property.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Property", id);
        }

        if (user.getRole() != com.setservicesinc.api.model.enums.Role.ADMIN
                && !property.getManager().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Property", id);
        }

        property.setName(request.name().trim());
        property.setAddress(request.address().trim());
        property.setCity(request.city().trim());
        property.setState(request.state().trim());
        property.setZip(request.zip().trim());

        property = propertyRepository.save(property);
        return PropertyResponse.from(property);
    }

    @Transactional
    public UnitResponse addUnit(Long propertyId, UnitRequest request, User user) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", propertyId));

        if (!property.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Property", propertyId);
        }

        if (user.getRole() != com.setservicesinc.api.model.enums.Role.ADMIN
                && !property.getManager().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Property", propertyId);
        }

        Unit unit = Unit.builder()
                .property(property)
                .unitNumber(request.unitNumber().trim())
                .build();

        unit = unitRepository.save(unit);
        return UnitResponse.from(unit);
    }
}
